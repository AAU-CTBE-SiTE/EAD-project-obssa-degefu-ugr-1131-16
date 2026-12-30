"use client";

import { useCallback, useEffect, useState } from "react";
import { RequireAuth } from "@/components/RequireAuth";
import { StatusMessage } from "@/components/StatusMessage";
import { apiRequest, ApiError, formatEtb } from "@/lib/api";
import { Order, PageResponse, Payment } from "@/lib/types";

const NEXT_STATUS: Record<string, string | undefined> = {
  PENDING: "CONFIRMED",
  CONFIRMED: "PREPARING",
  PREPARING: "READY",
};

export default function StaffPage() {
  return (
    <RequireAuth roles={["STAFF", "ADMIN"]}>
      <StaffDesk />
    </RequireAuth>
  );
}

function StaffDesk() {
  const [orders, setOrders] = useState<Order[]>([]);
  const [payments, setPayments] = useState<Payment[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(() => {
    setLoading(true);
    Promise.all([
      apiRequest<PageResponse<Order>>("/api/v1/staff/orders?size=20"),
      apiRequest<PageResponse<Payment>>("/api/v1/staff/payments?size=20"),
    ])
      .then(([orderPage, paymentPage]) => {
        setOrders(orderPage.content);
        setPayments(paymentPage.content);
      })
      .catch((err) => setError(err instanceof ApiError ? err.message : "Could not load the staff desk."))
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const advance = async (order: Order) => {
    const next =
      order.status === "READY"
        ? order.fulfillmentType === "PICKUP"
          ? "COMPLETED"
          : "OUT_FOR_DELIVERY"
        : order.status === "OUT_FOR_DELIVERY"
          ? "DELIVERED"
          : NEXT_STATUS[order.status];
    if (!next) {
      return;
    }
    try {
      await apiRequest<Order>(`/api/v1/staff/orders/${order.id}/status`, {
        method: "PATCH",
        body: JSON.stringify({ status: next }),
      });
      load();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Could not update the order.");
    }
  };

  const receiveCash = async (paymentId: number) => {
    try {
      await apiRequest<Payment>(`/api/v1/staff/payments/${paymentId}/receive`, { method: "POST" });
      load();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Could not mark cash received.");
    }
  };

  if (loading) {
    return <StatusMessage kind="loading">Loading staff desk...</StatusMessage>;
  }

  return (
    <section className="space-y-8">
      <h1 className="font-serif text-4xl">Staff desk</h1>
      {error ? <StatusMessage kind="error">{error}</StatusMessage> : null}
      <div>
        <h2 className="font-serif text-2xl">Orders</h2>
        {orders.length === 0 ? (
          <div className="mt-3">
            <StatusMessage kind="empty">No orders to show.</StatusMessage>
          </div>
        ) : (
          <div className="mt-3 space-y-3">
            {orders.map((order) => (
              <article key={order.id} className="rounded-[1.5rem] border border-[var(--line)] bg-[var(--paper)] p-5">
                <div className="flex flex-wrap justify-between gap-3">
                  <div>
                    <h3 className="font-serif text-xl">Order {order.id}</h3>
                    <p className="text-sm text-[var(--muted)]">
                      Branch {order.branchId} · {order.fulfillmentType} · {order.status} · {order.paymentStatus}
                    </p>
                  </div>
                  <p>{formatEtb(order.total)}</p>
                </div>
                <div className="mt-3 flex flex-wrap gap-2">
                  <button type="button" className="rounded-full bg-[var(--clay)] px-3 py-1 text-sm text-white" onClick={() => advance(order)}>
                    Advance status
                  </button>
                  {order.status === "PENDING" || order.status === "CONFIRMED" ? (
                    <button
                      type="button"
                      className="rounded-full border border-[var(--line)] px-3 py-1 text-sm"
                      onClick={async () => {
                        await apiRequest(`/api/v1/staff/orders/${order.id}/cancel`, { method: "POST" });
                        load();
                      }}
                    >
                      Cancel
                    </button>
                  ) : null}
                </div>
              </article>
            ))}
          </div>
        )}
      </div>
      <div>
        <h2 className="font-serif text-2xl">Payments</h2>
        {payments.length === 0 ? (
          <div className="mt-3">
            <StatusMessage kind="empty">No payments to show.</StatusMessage>
          </div>
        ) : (
          <div className="mt-3 space-y-3">
            {payments.map((payment) => (
              <article key={payment.id} className="flex flex-wrap items-center justify-between gap-3 rounded-[1.5rem] border border-[var(--line)] bg-[var(--paper)] p-5">
                <p className="text-sm">
                  Payment {payment.id} · order {payment.orderId} · {payment.method} · {payment.status} · {formatEtb(payment.amount)}
                </p>
                {payment.method === "CASH" && payment.status === "PENDING" ? (
                  <button type="button" className="rounded-full bg-[var(--clay)] px-3 py-1 text-sm text-white" onClick={() => receiveCash(payment.id)}>
                    Mark cash received
                  </button>
                ) : null}
              </article>
            ))}
          </div>
        )}
      </div>
    </section>
  );
}
