"use client";

import { useState } from "react";
import { StatusMessage } from "@/components/StatusMessage";
import { apiRequest, ApiError, newIdempotencyKey } from "@/lib/api";
import { Order, Payment } from "@/lib/types";

export function PaymentActions({ order, onPaid }: { order: Order; onPaid: () => void }) {
  const [payment, setPayment] = useState<Payment | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const startPayment = async (method: "CASH" | "SIMULATED") => {
    setLoading(true);
    setError(null);
    try {
      const created = await apiRequest<Payment>("/api/v1/payments", {
        method: "POST",
        idempotencyKey: newIdempotencyKey(),
        body: JSON.stringify({ orderId: order.id, method }),
      });
      setPayment(created);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Could not start payment.");
    } finally {
      setLoading(false);
    }
  };

  const verify = async () => {
    if (!payment) {
      return;
    }
    setLoading(true);
    setError(null);
    try {
      const verified = await apiRequest<Payment>(`/api/v1/payments/${payment.id}/verify`, { method: "POST" });
      setPayment(verified);
      onPaid();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Could not verify payment.");
    } finally {
      setLoading(false);
    }
  };

  if (order.paymentStatus === "PAID") {
    return <p className="text-sm text-[var(--muted)]">Paid</p>;
  }

  return (
    <div className="mt-3 space-y-2">
      {!payment ? (
        <div className="flex flex-wrap gap-2">
          {order.fulfillmentType === "PICKUP" ? (
            <button type="button" className="rounded-full border border-[var(--line)] px-3 py-1 text-sm" onClick={() => startPayment("CASH")} disabled={loading}>
              Pay cash at pickup
            </button>
          ) : null}
          <button type="button" className="rounded-full bg-[var(--clay)] px-3 py-1 text-sm text-white" onClick={() => startPayment("SIMULATED")} disabled={loading}>
            Pay online
          </button>
        </div>
      ) : payment.method === "CASH" ? (
        <p className="text-sm text-[var(--muted)]">Cash payment is waiting for staff to mark it received.</p>
      ) : payment.status === "PAID" ? (
        <p className="text-sm text-[var(--muted)]">Online payment verified.</p>
      ) : (
        <button type="button" className="rounded-full bg-[var(--clay)] px-3 py-1 text-sm text-white" onClick={verify} disabled={loading}>
          Verify simulated payment
        </button>
      )}
      {error ? <StatusMessage kind="error">{error}</StatusMessage> : null}
    </div>
  );
}
