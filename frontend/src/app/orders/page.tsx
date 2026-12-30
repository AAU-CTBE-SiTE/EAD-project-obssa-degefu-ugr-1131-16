"use client";

import { useCallback, useEffect, useState } from "react";
import { RequireAuth } from "@/components/RequireAuth";
import { StatusMessage } from "@/components/StatusMessage";
import { PaymentActions } from "@/components/PaymentActions";
import { apiRequest, ApiError, formatEtb } from "@/lib/api";
import { Order, PageResponse } from "@/lib/types";

export default function OrdersPage() {
  return (
    <RequireAuth roles={["CUSTOMER"]}>
      <OrdersList />
    </RequireAuth>
  );
}

function OrdersList() {
  const [orders, setOrders] = useState<Order[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(() => {
    setLoading(true);
    apiRequest<PageResponse<Order>>("/api/v1/orders?size=10")
      .then((page) => setOrders(page.content))
      .catch((err) => setError(err instanceof ApiError ? err.message : "Could not load orders."))
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const cancel = async (orderId: number) => {
    try {
      await apiRequest<Order>(`/api/v1/orders/${orderId}/cancel`, { method: "POST" });
      load();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Could not cancel the order.");
    }
  };

  if (loading) {
    return <StatusMessage kind="loading">Loading your orders...</StatusMessage>;
  }
  if (error) {
    return <StatusMessage kind="error">{error}</StatusMessage>;
  }
  if (orders.length === 0) {
    return <StatusMessage kind="empty">You have no orders yet.</StatusMessage>;
  }

  return (
    <section className="space-y-4">
      <h1 className="font-serif text-4xl">My orders</h1>
      {orders.map((order) => (
        <article key={order.id} className="rounded-[1.5rem] border border-[var(--line)] bg-[var(--paper)] p-5">
          <div className="flex flex-wrap items-start justify-between gap-3">
            <div>
              <h2 className="font-serif text-2xl">Order {order.id}</h2>
              <p className="text-sm text-[var(--muted)]">
                {order.fulfillmentType} · {order.status} · {order.paymentStatus}
              </p>
            </div>
            <p>{formatEtb(order.total)}</p>
          </div>
          <ul className="mt-3 text-sm text-[var(--muted)]">
            {order.items.map((item) => (
              <li key={`${order.id}-${item.foodItemId}`}>
                {item.quantity} × {item.name}
              </li>
            ))}
          </ul>
          <PaymentActions order={order} onPaid={load} />
          {order.status === "PENDING" || order.status === "CONFIRMED" ? (
            <button type="button" className="mt-3 text-sm text-[var(--clay)]" onClick={() => cancel(order.id)}>
              Cancel order
            </button>
          ) : null}
        </article>
      ))}
    </section>
  );
}
