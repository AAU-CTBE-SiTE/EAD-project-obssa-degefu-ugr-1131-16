"use client";

import Link from "next/link";
import { PageHeader } from "@/components/PageHeader";
import { StatusMessage } from "@/components/StatusMessage";
import { formatEtb } from "@/lib/api";
import { useCartStore } from "@/store/cartStore";

export default function CartPage() {
  const cart = useCartStore();

  if (!cart.hydrated) {
    return <StatusMessage kind="loading">Loading cart...</StatusMessage>;
  }

  if (cart.items.length === 0) {
    return (
      <section>
        <PageHeader title="Cart" description="Add dishes from a branch menu." />
        <StatusMessage kind="empty">Your cart is empty.</StatusMessage>
      </section>
    );
  }

  return (
    <section>
      <PageHeader eyebrow={cart.branchName} title="Cart" description="Change quantities before checkout." />
      <ul className="divide-y divide-[var(--line)] border-y border-[var(--line)]">
        {cart.items.map((item) => (
          <li key={item.foodItemId} className="flex flex-wrap items-center justify-between gap-4 py-4">
            <div>
              <p className="font-medium">{item.name}</p>
              <p className="text-sm text-[var(--muted)]">{formatEtb(item.price)}</p>
            </div>
            <div className="flex items-center gap-3 text-sm">
              <button type="button" onClick={() => cart.setQuantity(item.foodItemId, item.quantity - 1)}>
                −
              </button>
              <span>{item.quantity}</span>
              <button type="button" onClick={() => cart.setQuantity(item.foodItemId, item.quantity + 1)}>
                +
              </button>
              <button type="button" className="text-[var(--clay)]" onClick={() => cart.removeItem(item.foodItemId)}>
                Remove
              </button>
            </div>
          </li>
        ))}
      </ul>
      <div className="mt-6 flex items-center justify-between">
        <p>Subtotal {formatEtb(cart.subtotal())}</p>
        <Link href="/checkout" className="bg-[var(--ink)] px-5 py-2 text-sm text-[var(--paper)]">
          Checkout
        </Link>
      </div>
    </section>
  );
}
