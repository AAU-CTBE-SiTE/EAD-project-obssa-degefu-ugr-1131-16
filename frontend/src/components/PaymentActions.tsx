"use client";

import { useReducer } from "react";
import { StatusMessage } from "@/components/StatusMessage";
import { apiRequest, ApiError, newIdempotencyKey } from "@/lib/api";
import { Order, Payment } from "@/lib/types";

type PaymentState = {
  payment: Payment | null;
  submitting: boolean;
  error: string | null;
};

type PaymentAction =
  | { type: "submit" }
  | { type: "ready"; payment: Payment }
  | { type: "fail"; error: string };

function paymentReducer(state: PaymentState, action: PaymentAction): PaymentState {
  switch (action.type) {
    case "submit":
      return { ...state, submitting: true, error: null };
    case "ready":
      return { payment: action.payment, submitting: false, error: null };
    case "fail":
      return { ...state, submitting: false, error: action.error };
  }
}

export function PaymentActions({ order, onPaid }: { order: Order; onPaid: () => void }) {
  const [state, dispatch] = useReducer(paymentReducer, {
    payment: null,
    submitting: false,
    error: null,
  });

  const startPayment = async (method: "CASH" | "SIMULATED") => {
    dispatch({ type: "submit" });
    try {
      const created = await apiRequest<Payment>("/api/v1/payments", {
        method: "POST",
        idempotencyKey: newIdempotencyKey(),
        body: JSON.stringify({ orderId: order.id, method }),
      });
      dispatch({ type: "ready", payment: created });
    } catch (error) {
      dispatch({
        type: "fail",
        error: error instanceof ApiError ? error.message : "Could not start payment.",
      });
    }
  };

  const verify = async () => {
    if (!state.payment) {
      return;
    }
    dispatch({ type: "submit" });
    try {
      const verified = await apiRequest<Payment>(`/api/v1/payments/${state.payment.id}/verify`, { method: "POST" });
      dispatch({ type: "ready", payment: verified });
      onPaid();
    } catch (error) {
      dispatch({
        type: "fail",
        error: error instanceof ApiError ? error.message : "Could not verify payment.",
      });
    }
  };

  if (order.paymentStatus === "PAID") {
    return <p className="mt-6 text-sm text-[var(--muted)]">This order is paid.</p>;
  }

  return (
    <div className="mt-6 space-y-3">
      {!state.payment ? (
        <div className="flex flex-wrap gap-4 text-sm">
          {order.fulfillmentType === "PICKUP" ? (
            <button type="button" className="border-b border-[var(--line)]" onClick={() => void startPayment("CASH")} disabled={state.submitting}>
              Pay cash at pickup
            </button>
          ) : null}
          <button type="button" className="border-b border-[var(--clay)] text-[var(--clay)]" onClick={() => void startPayment("SIMULATED")} disabled={state.submitting}>
            Pay online
          </button>
        </div>
      ) : state.payment.method === "CASH" ? (
        <p className="text-sm text-[var(--muted)]">Cash payment is waiting for staff to mark it received.</p>
      ) : state.payment.status === "PAID" ? (
        <p className="text-sm text-[var(--muted)]">Online payment verified.</p>
      ) : (
        <button type="button" className="bg-[var(--ink)] px-4 py-2 text-sm text-[var(--paper)]" onClick={() => void verify()} disabled={state.submitting}>
          Verify simulated payment
        </button>
      )}
      {state.submitting ? <StatusMessage kind="loading">Updating payment...</StatusMessage> : null}
      {state.error ? <StatusMessage kind="error">{state.error}</StatusMessage> : null}
    </div>
  );
}
