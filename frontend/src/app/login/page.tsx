"use client";

import { FormEvent, useState } from "react";
import { useRouter } from "next/navigation";
import { homeForRole, useAuth } from "@/context/AuthContext";
import { ApiError } from "@/lib/api";
import { StatusMessage } from "@/components/StatusMessage";

export default function LoginPage() {
  const router = useRouter();
  const { login, register } = useAuth();
  const [mode, setMode] = useState<"login" | "register">("login");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const onSubmit = async (event: FormEvent) => {
    event.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const user = mode === "login" ? await login(email, password) : await register(email, password);
      router.push(homeForRole(user.role));
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Unable to reach the gateway.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="mx-auto max-w-md rounded-[2rem] border border-[var(--line)] bg-[var(--paper)] p-8">
      <h1 className="font-serif text-3xl">{mode === "login" ? "Sign in" : "Create a customer account"}</h1>
      <p className="mt-2 text-sm text-[var(--muted)]">
        Seeded accounts: customer, staff, driver, and admin at ferfertera.et.
      </p>
      <form className="mt-6 space-y-4" onSubmit={onSubmit}>
        <label className="block text-sm">
          Email
          <input
            className="mt-1 w-full rounded-xl border border-[var(--line)] bg-white px-3 py-2"
            type="email"
            value={email}
            onChange={(event) => setEmail(event.target.value)}
            required
          />
        </label>
        <label className="block text-sm">
          Password
          <input
            className="mt-1 w-full rounded-xl border border-[var(--line)] bg-white px-3 py-2"
            type="password"
            value={password}
            onChange={(event) => setPassword(event.target.value)}
            required
            minLength={8}
          />
        </label>
        {error ? <StatusMessage kind="error">{error}</StatusMessage> : null}
        <button
          type="submit"
          disabled={loading}
          className="w-full rounded-full bg-[var(--clay)] px-4 py-2 text-white disabled:opacity-60"
        >
          {loading ? "Please wait..." : mode === "login" ? "Sign in" : "Register"}
        </button>
      </form>
      <button
        type="button"
        className="mt-4 text-sm text-[var(--clay)]"
        onClick={() => setMode(mode === "login" ? "register" : "login")}
      >
        {mode === "login" ? "Need a customer account?" : "Already have an account?"}
      </button>
    </div>
  );
}
