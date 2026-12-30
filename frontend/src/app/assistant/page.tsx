"use client";

import { FormEvent, useEffect, useReducer, useRef } from "react";
import { PageHeader } from "@/components/PageHeader";
import { RequireAuth } from "@/components/RequireAuth";
import { StatusMessage } from "@/components/StatusMessage";
import { streamAssistantChat } from "@/lib/aiChat";
import { ApiError } from "@/lib/api";
import { ToolCallRecord } from "@/lib/types";
import { useAuthStore } from "@/store/authStore";

type ChatMessage = {
  id: string;
  role: "user" | "assistant";
  content: string;
  toolCalls?: ToolCallRecord[];
};

type ChatState = {
  draft: string;
  messages: ChatMessage[];
  streaming: boolean;
  status: string | null;
  error: string | null;
};

type ChatAction =
  | { type: "draft"; value: string }
  | { type: "submit"; userMessage: ChatMessage; assistantMessage: ChatMessage }
  | { type: "status"; value: string }
  | { type: "token"; value: string }
  | { type: "done"; answer: string; toolCalls: ToolCallRecord[] }
  | { type: "fail"; error: string };

function chatReducer(state: ChatState, action: ChatAction): ChatState {
  switch (action.type) {
    case "draft":
      return { ...state, draft: action.value };
    case "submit":
      return {
        ...state,
        draft: "",
        streaming: true,
        status: "Looking up live restaurant data...",
        error: null,
        messages: [...state.messages, action.userMessage, action.assistantMessage],
      };
    case "status":
      return { ...state, status: action.value };
    case "token": {
      const messages = [...state.messages];
      const last = messages[messages.length - 1];
      if (last?.role === "assistant") {
        messages[messages.length - 1] = { ...last, content: last.content + action.value };
      }
      return { ...state, status: null, messages };
    }
    case "done": {
      const messages = [...state.messages];
      const last = messages[messages.length - 1];
      if (last?.role === "assistant") {
        messages[messages.length - 1] = {
          ...last,
          content: action.answer || last.content,
          toolCalls: action.toolCalls,
        };
      }
      return { ...state, streaming: false, status: null, messages };
    }
    case "fail":
      return { ...state, streaming: false, status: null, error: action.error };
  }
}

export default function AssistantPage() {
  return (
    <RequireAuth roles={["CUSTOMER", "STAFF", "ADMIN"]}>
      <AssistantChat />
    </RequireAuth>
  );
}

function AssistantChat() {
  const role = useAuthStore((state) => state.user?.role);
  const [state, dispatch] = useReducer(chatReducer, {
    draft: "",
    messages: [],
    streaming: false,
    status: null,
    error: null,
  });
  const bottomRef = useRef<HTMLDivElement | null>(null);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [state.messages, state.status]);

  const suggestions =
    role === "CUSTOMER"
      ? ["Is kitfo spicy at Bole?", "What vegetarian dishes are on the Bole menu?", "What is the status of my recent orders?"]
      : role === "ADMIN"
        ? ["Which branches are open and how busy are they?", "Is Gerji taking orders?", "Summarize current orders for branch 1 by status."]
        : ["Summarize current orders for branch 1 by status.", "Which Bole dishes are unavailable?", "List pending orders at Bole."];

  const send = async (question: string) => {
    const trimmed = question.trim();
    if (!trimmed || state.streaming) {
      return;
    }
    const history = state.messages.map((message) => ({ role: message.role, content: message.content }));
    dispatch({
      type: "submit",
      userMessage: { id: crypto.randomUUID(), role: "user", content: trimmed },
      assistantMessage: { id: crypto.randomUUID(), role: "assistant", content: "" },
    });
    try {
      await streamAssistantChat(trimmed, history, {
        onStatus: (text) => dispatch({ type: "status", value: text }),
        onToken: (text) => dispatch({ type: "token", value: text }),
        onDone: (event) => dispatch({ type: "done", answer: event.answer, toolCalls: event.toolCalls ?? [] }),
      });
    } catch (error) {
      dispatch({
        type: "fail",
        error: error instanceof ApiError ? error.message : "The assistant could not answer.",
      });
    }
  };

  const onSubmit = async (event: FormEvent) => {
    event.preventDefault();
    await send(state.draft);
  };

  return (
    <section className="mx-auto flex max-w-3xl flex-col">
      <PageHeader
        title="Chat"
        description={
          role === "CUSTOMER"
            ? "Ask about dishes, branch hours, or your own orders. Answers stream in as the assistant reads live data."
            : "Ask about restaurants, menus, or kitchen orders. Answers stream in as the assistant reads live data."
        }
      />
      <div className="mb-4 flex flex-wrap gap-2">
        {suggestions.map((suggestion) => (
          <button key={suggestion} type="button" className="chip" onClick={() => send(suggestion)} disabled={state.streaming}>
            {suggestion}
          </button>
        ))}
      </div>
      <div className="min-h-80 space-y-4 border border-[var(--line)] bg-[var(--paper)] p-4">
        {state.messages.length === 0 ? (
          <StatusMessage kind="empty">Ask a question to start the chat.</StatusMessage>
        ) : null}
        {state.messages.map((message) => (
          <article key={message.id} className={message.role === "user" ? "ml-10 text-right" : "mr-10"}>
            <p className="text-[11px] uppercase tracking-[0.16em] text-[var(--gold)]">
              {message.role === "user" ? "You" : "Ferfer Tera"}
            </p>
            <p className="mt-1 whitespace-pre-wrap leading-7">{message.content || (state.streaming ? "…" : "")}</p>
            {message.toolCalls && message.toolCalls.length > 0 ? (
              <ul className="mt-3 space-y-2 text-left text-xs text-[var(--muted)]">
                {message.toolCalls.map((call, index) => (
                  <li key={`${call.toolName}-${index}`}>
                    {call.toolName} · {call.status}
                    <span className="mt-0.5 block break-all">{call.summary}</span>
                  </li>
                ))}
              </ul>
            ) : null}
          </article>
        ))}
        {state.status ? <StatusMessage kind="loading">{state.status}</StatusMessage> : null}
        {state.error ? <StatusMessage kind="error">{state.error}</StatusMessage> : null}
        <div ref={bottomRef} />
      </div>
      <form className="mt-4 flex gap-3" onSubmit={onSubmit}>
        <input
          className="flex-1 border border-[var(--line)] bg-[var(--paper)] px-3 py-2"
          value={state.draft}
          onChange={(event) => dispatch({ type: "draft", value: event.target.value })}
          placeholder={role === "CUSTOMER" ? "Ask about a dish or your order" : "Ask about a restaurant or the kitchen"}
          required
        />
        <button type="submit" disabled={state.streaming} className="order-button disabled:opacity-60">
          {state.streaming ? "Streaming..." : "Send"}
        </button>
      </form>
    </section>
  );
}
