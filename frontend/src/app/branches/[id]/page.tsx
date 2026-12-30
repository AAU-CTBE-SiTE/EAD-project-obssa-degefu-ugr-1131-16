"use client";

import Link from "next/link";
import { useParams } from "next/navigation";
import { useEffect, useState } from "react";
import { StatusMessage } from "@/components/StatusMessage";
import { useAuth } from "@/context/AuthContext";
import { apiRequest, ApiError, formatEtb } from "@/lib/api";
import { addCartItem, cartTotal, readCart } from "@/lib/cart";
import { Branch, CartState, MenuItem } from "@/lib/types";

export default function BranchMenuPage() {
  const params = useParams<{ id: string }>();
  const { user } = useAuth();
  const [branch, setBranch] = useState<Branch | null>(null);
  const [menu, setMenu] = useState<MenuItem[]>([]);
  const [cart, setCart] = useState<CartState | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const branchId = params.id;
    Promise.all([
      apiRequest<Branch>(`/api/v1/branches/${branchId}`),
      apiRequest<MenuItem[]>(`/api/v1/branches/${branchId}/menu`),
    ])
      .then(([branchResponse, menuResponse]) => {
        setBranch(branchResponse);
        setMenu(menuResponse);
        setCart(readCart());
      })
      .catch((err) => setError(err instanceof ApiError ? err.message : "Could not load this menu."))
      .finally(() => setLoading(false));
  }, [params.id]);

  if (loading) {
    return <StatusMessage kind="loading">Loading menu...</StatusMessage>;
  }
  if (error) {
    return <StatusMessage kind="error">{error}</StatusMessage>;
  }
  if (!branch) {
    return <StatusMessage kind="empty">This branch was not found.</StatusMessage>;
  }

  return (
    <section>
      <p className="text-sm text-[var(--muted)]">{branch.address}</p>
      <h1 className="font-serif text-4xl">{branch.branchName}</h1>
      {!branch.active ? (
        <div className="mt-4">
          <StatusMessage kind="empty">This branch is paused and is not taking orders.</StatusMessage>
        </div>
      ) : null}
      {menu.length === 0 ? (
        <div className="mt-6">
          <StatusMessage kind="empty">This branch has no menu items yet.</StatusMessage>
        </div>
      ) : (
        <div className="mt-6 grid gap-4">
          {menu.map((item) => (
            <article key={item.foodItemId} className="rounded-[1.5rem] border border-[var(--line)] bg-[var(--paper)] p-5">
              <div className="flex items-start justify-between gap-4">
                <div>
                  <h2 className="font-serif text-2xl">{item.name}</h2>
                  <p className="mt-1 text-sm text-[var(--muted)]">{item.description}</p>
                  <p className="mt-2 text-xs uppercase tracking-wide text-[var(--gold)]">
                    {item.categoryName}
                    {item.vegetarian ? " · vegetarian" : ""}
                    {item.spicy ? " · spicy" : ""}
                    {!item.available ? " · unavailable" : ""}
                  </p>
                </div>
                <div className="text-right">
                  <p>{formatEtb(item.price)}</p>
                  {user?.role === "CUSTOMER" && branch.active && item.available ? (
                    <button
                      type="button"
                      className="mt-3 rounded-full bg-[var(--clay)] px-3 py-1 text-sm text-white"
                      onClick={() =>
                        setCart(
                          addCartItem(branch.branchId, branch.branchName, {
                            foodItemId: item.foodItemId,
                            name: item.name,
                            price: item.price,
                            quantity: 1,
                          })
                        )
                      }
                    >
                      Add
                    </button>
                  ) : null}
                </div>
              </div>
            </article>
          ))}
        </div>
      )}
      {cart && cart.branchId === branch.branchId ? (
        <div className="sticky bottom-4 mt-6 flex items-center justify-between rounded-full bg-[var(--ink)] px-5 py-3 text-white">
          <span>
            {cart.items.length} items · {formatEtb(cartTotal(cart))}
          </span>
          <Link href="/checkout" className="rounded-full bg-[var(--clay)] px-4 py-1 text-sm">
            Checkout
          </Link>
        </div>
      ) : null}
    </section>
  );
}
