"use client";

import { FormEvent, useReducer } from "react";
import { PageHeader } from "@/components/PageHeader";
import { RequireAuth } from "@/components/RequireAuth";
import { StatusMessage } from "@/components/StatusMessage";
import { apiRequest, ApiError } from "@/lib/api";
import { AiQueryResponse } from "@/lib/types";
import { useAuthStore } from "@/store/authStore";

type AssistantState = {
  question: string;
  result: AiQueryResponse | null;
  submitting: boolean;
  error: string | null;
};

type AssistantAction =
  | { type: "question"; value: string }
  | { type: "submit" }
  | { type: "ready"; result: AiQueryResponse }
  | { type: "fail"; error: string };

function assistantReducer(state: AssistantState, action: AssistantAction): AssistantState {
  switch (action.type) {
    case "question":
      return { ...state, question: action.value };
    case "submit":
      return { ...state, submitting: true, error: null };
    case "ready":
      return { ...state, submitting: false, result: action.result };
    case "fail":
      return { ...state, submitting: false, error: action.error };
  }
}

export default function AssistantPage() {
  return (
    <RequireAuth roles={["CUSTOMER", "STAFF", "ADMIN"]}>
      <AssistantForm />
    </RequireAuth>
  );
}

function AssistantForm() {
  const role = useAuthStore((state) => state.user?.role);
  const [state, dispatch] = useReducer(assistantReducer, {
    question:
      role === "CUSTOMER"
        ? "What is the status of my recent orders?"
        : "Summarize current orders for branch 1 by status.",
    result: null,
    submitting: false,
    error: null,
  });

  const onSubmit = async (event: FormEvent) => {
    event.preventDefault();
    dispatch({ type: "submit" });
    try {
      const result = await apiRequest<AiQueryResponse>("/api/v1/ai/query", {
        method: "POST",
        body: JSON.stringify({ question: state.question }),
      });
      dispatch({ type: "ready", result });
    } catch (error) {
      dispatch({
        type: "fail",
        error: error instanceof ApiError ? error.message : "The assistant could not answer.",
      });
    }
  };

  return (
    <section className="max-w-3xl">
      <PageHeader
        title="Assistant"
        description="Ask about branches, menus, or orders. Each answer lists the live tool calls that produced it."
      />
      <form className="space-y-4" onSubmit={onSubmit}>
        <textarea
          className="min-h-28 w-full border border-[var(--line)] bg-[var(--paper)] px-4 py-3"
          value={state.question}
          onChange={(event) => dispatch({ type: "question", value: event.target.value })}
          required
        />
        <button type="submit" disabled={state.submitting} className="bg-[var(--ink)] px-5 py-2 text-sm text-[var(--paper)] disabled:opacity-60">
          {state.submitting ? "Asking..." : "Ask"}
        </button>
      </form>
      {state.submitting ? (
        <div className="mt-6">
          <StatusMessage kind="loading">Reading live restaurant data. This can take a minute.</StatusMessage>
        </div>
      ) : null}
      {state.error ? (
        <div className="mt-6">
          <StatusMessage kind="error">{state.error}</StatusMessage>
        </div>
      ) : null}
      {state.result ? (
        <div className="mt-8 space-y-6">
          <article>
            <p className="text-xs uppercase tracking-[0.18em] text-[var(--gold)]">{state.result.model}</p>
            <p className="mt-3 whitespace-pre-wrap leading-7">{state.result.answer}</p>
          </article>
          <section>
            <h2 className="font-serif text-2xl">Tool calls</h2>
            {state.result.toolCalls.length === 0 ? (
              <div className="mt-3">
                <StatusMessage kind="empty">This answer did not use a tool.</StatusMessage>
              </div>
            ) : (
              <ul className="mt-3 divide-y divide-[var(--line)] border-y border-[var(--line)] text-sm">
                {state.result.toolCalls.map((call, index) => (
                  <li key={`${call.toolName}-${index}`} className="py-3">
                    <p className="font-medium">
                      {call.toolName} · {call.status}
                    </p>
                    <p className="break-all text-[var(--muted)]">{call.arguments}</p>
                    <p className="mt-1 break-all">{call.summary}</p>
                  </li>
                ))}
              </ul>
            )}
          </section>
        </div>
      ) : null}
    </section>
  );
}
