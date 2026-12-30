import { API_BASE, ApiError } from "@/lib/api";
import { ToolCallRecord } from "@/lib/types";

export interface ChatTurn {
  role: "user" | "assistant";
  content: string;
}

export interface ChatDoneEvent {
  question: string;
  answer: string;
  model: string;
  toolCalls: ToolCallRecord[];
  durationMs?: number;
}

interface StreamHandlers {
  onStatus?: (text: string) => void;
  onToken?: (text: string) => void;
  onDone?: (event: ChatDoneEvent) => void;
}

async function refreshSession(): Promise<boolean> {
  const response = await fetch(`${API_BASE}/api/v1/auth/refresh`, {
    method: "POST",
    credentials: "include",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({}),
  });
  return response.ok;
}

export async function streamAssistantChat(
  question: string,
  history: ChatTurn[],
  handlers: StreamHandlers,
  retried = false
): Promise<void> {
  const response = await fetch(`${API_BASE}/api/v1/ai/chat`, {
    method: "POST",
    credentials: "include",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ question, history }),
  });

  if (response.status === 401 && !retried) {
    const refreshed = await refreshSession();
    if (refreshed) {
      return streamAssistantChat(question, history, handlers, true);
    }
  }

  if (!response.ok || !response.body) {
    throw new ApiError(response.status, response.status === 401 ? "Please sign in again." : "The assistant could not answer.");
  }

  const reader = response.body.getReader();
  const decoder = new TextDecoder();
  let buffer = "";

  while (true) {
    const { done, value } = await reader.read();
    if (done) {
      break;
    }
    buffer += decoder.decode(value, { stream: true });
    const chunks = buffer.split("\n\n");
    buffer = chunks.pop() ?? "";
    for (const chunk of chunks) {
      dispatchEvent(chunk, handlers);
    }
  }
  if (buffer.trim()) {
    dispatchEvent(buffer, handlers);
  }
}

function dispatchEvent(chunk: string, handlers: StreamHandlers) {
  let event = "message";
  const dataLines: string[] = [];
  for (const line of chunk.split("\n")) {
    if (line.startsWith("event:")) {
      event = line.slice(6).trim();
    } else if (line.startsWith("data:")) {
      dataLines.push(line.slice(5).trim());
    }
  }
  if (dataLines.length === 0) {
    return;
  }
  const payload = JSON.parse(dataLines.join("\n")) as { text?: string } & ChatDoneEvent;
  if (event === "status" && payload.text) {
    handlers.onStatus?.(payload.text);
  } else if (event === "token" && payload.text) {
    handlers.onToken?.(payload.text);
  } else if (event === "done") {
    handlers.onDone?.(payload);
  } else if (event === "error") {
    throw new ApiError(503, payload.text || "The assistant could not answer.");
  }
}
