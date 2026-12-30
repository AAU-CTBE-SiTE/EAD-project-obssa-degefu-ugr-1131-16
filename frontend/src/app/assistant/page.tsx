"use client";

import { FormEvent, useState } from "react";
import { RequireAuth } from "@/components/RequireAuth";
import { StatusMessage } from "@/components/StatusMessage";
import { useAuth } from "@/context/AuthContext";
import { apiRequest, ApiError } from "@/lib/api";
import { AiQueryResponse } from "@/lib/types";

export default function AssistantPage() {
  return (
    <RequireAuth roles={["CUSTOMER", "STAFF", "ADMIN"]}>
      <AssistantForm />
    </RequireAuth>
  );
}

function AssistantForm() {
  const { user } = useAuth();
  const [question, setQuestion] = useState(
    user?.role === "CUSTOMER"
      ? "What is the status of my recent orders?"
      : "Summarize current orders for branch 1 by status."
  );
  const [result, setResult] = useState<AiQueryResponse | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const onSubmit = async (event: FormEvent) => {
    event.preventDefault();
    setLoading(true);
    setError(null);
    try {
      const response = await apiRequest<AiQueryResponse>("/api/v1/ai/query", {
        method: "POST",
        body: JSON.stringify({ question }),
      });
      setResult(response);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "The assistant could not answer.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <section className="space-y-6">
      <h1 className="font-serif text-4xl">Assistant</h1>
      <p className="text-sm text-[var(--muted)]">
        Answers come from live branch, menu, and order tools. Tool calls are listed under each reply.
      </p>
      <form className="space-y-3" onSubmit={onSubmit}>
        <textarea
          className="min-h-28 w-full rounded-[1.5rem] border border-[var(--line)] bg-[var(--paper)] px-4 py-3"
          value={question}
          onChange={(event) => setQuestion(event.target.value)}
          required
        />
        <button type="submit" disabled={loading} className="rounded-full bg-[var(--clay)] px-5 py-2 text-white disabled:opacity-60">
          {loading ? "Asking the assistant..." : "Ask"}
        </button>
      </form>
      {loading ? <StatusMessage kind="loading">The assistant is reading live restaurant data. This can take a minute.</StatusMessage> : null}
      {error ? <StatusMessage kind="error">{error}</StatusMessage> : null}
      {result ? (
        <div className="space-y-4">
          <article className="rounded-[1.5rem] border border-[var(--line)] bg-[var(--paper)] p-5">
            <p className="text-xs uppercase tracking-wide text-[var(--gold)]">{result.model}</p>
            <p className="mt-3 whitespace-pre-wrap">{result.answer}</p>
          </article>
          <div>
            <h2 className="font-serif text-2xl">Tool calls</h2>
            {result.toolCalls.length === 0 ? (
              <div className="mt-3">
                <StatusMessage kind="empty">This answer did not use a tool.</StatusMessage>
              </div>
            ) : (
              <div className="mt-3 overflow-x-auto rounded-[1.5rem] border border-[var(--line)] bg-[var(--paper)]">
                <table className="min-w-full text-left text-sm">
                  <thead>
                    <tr className="border-b border-[var(--line)] text-[var(--muted)]">
                      <th className="px-4 py-3">Tool</th>
                      <th className="px-4 py-3">Arguments</th>
                      <th className="px-4 py-3">Status</th>
                      <th className="px-4 py-3">Summary</th>
                    </tr>
                  </thead>
                  <tbody>
                    {result.toolCalls.map((call, index) => (
                      <tr key={`${call.toolName}-${index}`} className="border-b border-[var(--line)] last:border-0">
                        <td className="px-4 py-3">{call.toolName}</td>
                        <td className="px-4 py-3">{call.arguments}</td>
                        <td className="px-4 py-3">{call.status}</td>
                        <td className="px-4 py-3">{call.summary}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>
      ) : null}
    </section>
  );
}
