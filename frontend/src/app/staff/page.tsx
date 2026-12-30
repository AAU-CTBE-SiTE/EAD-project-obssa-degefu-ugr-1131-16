"use client";

import { useState } from "react";
import { PageHeader } from "@/components/PageHeader";
import { RequireAuth } from "@/components/RequireAuth";
import { StatusMessage } from "@/components/StatusMessage";
import { useResource } from "@/hooks/useResource";
import { apiRequest, ApiError, formatEtb } from "@/lib/api";
import { statusLabel } from "@/lib/labels";
import { Order, PageResponse, Payment } from "@/lib/types";

const NEXT_STATUS: Record<string, string | undefined> = {
  PENDING: "CONFIRMED",
  CONFIRMED: "PREPARING",
  PREPARING: "READY",
};

const COLUMNS = ["PENDING", "CONFIRMED", "PREPARING", "READY", "OUT_FOR_DELIVERY"];

export default function StaffPage() {
  return (
    <RequireAuth roles={["STAFF", "ADMIN"]}>
      <StaffDesk />
    </RequireAuth>
  );
}

function StaffDesk() {
  const desk = useResource(async () => {
    const [orders, payments] = await Promise.all([
      apiRequest<PageResponse<Order>>("/api/v1/staff/orders?size=20"),
      apiRequest<PageResponse<Payment>>("/api/v1/staff/payments?size=20"),
    ]);
    return { orders: orders.content, payments: payments.content };
  }, []);
  const [actionError, setActionError] = useState<string | null>(null);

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
      await desk.reload();
    } catch (error) {
      setActionError(error instanceof ApiError ? error.message : "Could not update the order.");
    }
  };

  const receiveCash = async (paymentId: number) => {
    try {
      await apiRequest<Payment>(`/api/v1/staff/payments/${paymentId}/receive`, { method: "POST" });
      await desk.reload();
    } catch (error) {
      setActionError(error instanceof ApiError ? error.message : "Could not mark cash received.");
    }
  };

  if (desk.status === "loading") {
    return <StatusMessage kind="loading">Loading kitchen desk...</StatusMessage>;
  }
  if (desk.status === "error") {
    return <StatusMessage kind="error">{desk.error}</StatusMessage>;
  }

  const orders = desk.data?.orders ?? [];
  const payments = desk.data?.payments ?? [];

  return (
    <section className="space-y-10">
      <PageHeader title="Kitchen" description="Confirm only after payment. Move each ticket forward as the food is prepared." />
      {actionError ? <StatusMessage kind="error">{actionError}</StatusMessage> : null}
      {orders.length === 0 ? <StatusMessage kind="empty">No orders to show.</StatusMessage> : null}
      <div className="grid gap-6 lg:grid-cols-3">
        {COLUMNS.map((column) => {
          const columnOrders = orders.filter((order) => order.status === column);
          return (
            <section key={column}>
              <h2 className="font-serif text-xl">{statusLabel(column)}</h2>
              {columnOrders.length === 0 ? (
                <p className="mt-3 text-sm text-[var(--muted)]">None</p>
              ) : (
                <ul className="mt-3 space-y-4">
                  {columnOrders.map((order) => (
                    <li key={order.id} className="border-t border-[var(--line)] pt-3">
                      <p className="font-medium">Order {order.id}</p>
                      <p className="text-sm text-[var(--muted)]">
                        Branch {order.branchId} · {order.fulfillmentType.toLowerCase()} · {statusLabel(order.paymentStatus)}
                      </p>
                      <p className="mt-1 text-sm">{formatEtb(order.total)}</p>
                      <div className="mt-2 flex gap-3 text-sm">
                        <button type="button" className="text-[var(--clay)]" onClick={() => void advance(order)}>
                          Advance
                        </button>
                        {order.status === "PENDING" || order.status === "CONFIRMED" ? (
                          <button
                            type="button"
                            onClick={async () => {
                              await apiRequest(`/api/v1/staff/orders/${order.id}/cancel`, { method: "POST" });
                              await desk.reload();
                            }}
                          >
                            Cancel
                          </button>
                        ) : null}
                      </div>
                    </li>
                  ))}
                </ul>
              )}
            </section>
          );
        })}
      </div>
      <section>
        <h2 className="font-serif text-2xl">Payments</h2>
        {payments.length === 0 ? (
          <div className="mt-3">
            <StatusMessage kind="empty">No payments to show.</StatusMessage>
          </div>
        ) : (
          <ul className="mt-3 divide-y divide-[var(--line)] border-y border-[var(--line)]">
            {payments.map((payment) => (
              <li key={payment.id} className="flex flex-wrap items-center justify-between gap-3 py-3 text-sm">
                <span>
                  Order {payment.orderId} · {payment.method.toLowerCase()} · {statusLabel(payment.status)} · {formatEtb(payment.amount)}
                </span>
                {payment.method === "CASH" && payment.status === "PENDING" ? (
                  <button type="button" className="text-[var(--clay)]" onClick={() => void receiveCash(payment.id)}>
                    Mark cash received
                  </button>
                ) : null}
              </li>
            ))}
          </ul>
        )}
      </section>
    </section>
  );
}
