"use client";

import { FormEvent, useEffect, useReducer } from "react";
import { useRouter } from "next/navigation";
import { PageHeader } from "@/components/PageHeader";
import { StatusMessage } from "@/components/StatusMessage";
import { ApiError } from "@/lib/api";
import { homeForRole, useAuthStore } from "@/store/authStore";

type LoginState = {
  mode: "login" | "register";
  email: string;
  password: string;
  submitting: boolean;
  error: string | null;
};

type LoginAction =
  | { type: "mode"; mode: "login" | "register" }
  | { type: "field"; field: "email" | "password"; value: string }
  | { type: "submit" }
  | { type: "fail"; error: string }
  | { type: "done" };

function loginReducer(state: LoginState, action: LoginAction): LoginState {
  switch (action.type) {
    case "mode":
      return { ...state, mode: action.mode, error: null };
    case "field":
      return { ...state, [action.field]: action.value };
    case "submit":
      return { ...state, submitting: true, error: null };
    case "fail":
      return { ...state, submitting: false, error: action.error };
    case "done":
      return { ...state, submitting: false };
  }
}

export default function LoginPage() {
  const router = useRouter();
  const login = useAuthStore((state) => state.login);
  const register = useAuthStore((state) => state.register);
  const user = useAuthStore((state) => state.user);
  const status = useAuthStore((state) => state.status);
  const [state, dispatch] = useReducer(loginReducer, {
    mode: "login",
    email: "",
    password: "",
    submitting: false,
    error: null,
  });

  useEffect(() => {
    if (status === "signedIn" && user) {
      router.replace(homeForRole(user.role));
    }
  }, [status, user, router]);

  if (status === "checking") {
    return <StatusMessage kind="loading">Checking your session...</StatusMessage>;
  }

  const onSubmit = async (event: FormEvent) => {
    event.preventDefault();
    dispatch({ type: "submit" });
    try {
      const user =
        state.mode === "login"
          ? await login(state.email, state.password)
          : await register(state.email, state.password);
      dispatch({ type: "done" });
      router.replace(homeForRole(user.role));
    } catch (error) {
      dispatch({
        type: "fail",
        error: error instanceof ApiError ? error.message : "Unable to reach the gateway.",
      });
    }
  };

  return (
    <div className="grid gap-12 lg:grid-cols-[0.9fr_1.1fr]">
      <PageHeader
        eyebrow="Account"
        title={state.mode === "login" ? "Sign in to order." : "Create a customer account."}
        description="Customers place orders. Staff run the kitchen desk. The assistant uses the same signed-in session."
      />
      <form className="max-w-md space-y-5" onSubmit={onSubmit}>
        <label className="block text-sm">
          Email
          <input
            className="field mt-2"
            type="email"
            value={state.email}
            onChange={(event) => dispatch({ type: "field", field: "email", value: event.target.value })}
            required
          />
        </label>
        <label className="block text-sm">
          Password
          <input
            className="field mt-2"
            type="password"
            value={state.password}
            onChange={(event) => dispatch({ type: "field", field: "password", value: event.target.value })}
            required
            minLength={8}
          />
        </label>
        {state.submitting ? <StatusMessage kind="loading">{state.mode === "login" ? "Signing in..." : "Creating account..."}</StatusMessage> : null}
        {state.error ? <StatusMessage kind="error">{state.error}</StatusMessage> : null}
        <button type="submit" disabled={state.submitting} className="bg-[var(--ink)] px-5 py-2 text-sm text-[var(--paper)] disabled:opacity-60">
          {state.submitting ? "Please wait..." : state.mode === "login" ? "Sign in" : "Register"}
        </button>
        <button
          type="button"
          className="block text-sm text-[var(--clay)]"
          onClick={() => dispatch({ type: "mode", mode: state.mode === "login" ? "register" : "login" })}
        >
          {state.mode === "login" ? "Need a customer account?" : "Already have an account?"}
        </button>
        <details className="text-sm text-[var(--muted)]">
          <summary>Demo accounts</summary>
          <p className="mt-2">customer@, staff@, driver@, admin@ ferfertera.et</p>
        </details>
      </form>
    </div>
  );
}
