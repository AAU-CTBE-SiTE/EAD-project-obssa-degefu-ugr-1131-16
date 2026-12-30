"use client";

import { FormEvent, useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { RequireAuth } from "@/components/RequireAuth";
import { StatusMessage } from "@/components/StatusMessage";
import { apiRequest, ApiError, formatEtb, newIdempotencyKey } from "@/lib/api";
import { cartTotal, readCart, writeCart } from "@/lib/cart";
import { CartState, Order, SavedAddress } from "@/lib/types";

export default function CheckoutPage() {
  return (
    <RequireAuth roles={["CUSTOMER"]}>
      <CheckoutForm />
    </RequireAuth>
  );
}

function CheckoutForm() {
  const router = useRouter();
  const [cart, setCart] = useState<CartState | null>(null);
  const [addresses, setAddresses] = useState<SavedAddress[]>([]);
  const [fulfillmentType, setFulfillmentType] = useState<"PICKUP" | "DELIVERY">("PICKUP");
  const [savedAddressId, setSavedAddressId] = useState<number | "">("");
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    setCart(readCart());
    apiRequest<SavedAddress[]>("/api/v1/customers/me/addresses")
      .then(setAddresses)
      .catch(() => setAddresses([]));
  }, []);

  const onSubmit = async (event: FormEvent) => {
    event.preventDefault();
    if (!cart) {
      return;
    }
    setLoading(true);
    setError(null);
    try {
      const order = await apiRequest<Order>("/api/v1/orders", {
        method: "POST",
        idempotencyKey: newIdempotencyKey(),
        body: JSON.stringify({
          branchId: cart.branchId,
          fulfillmentType,
          savedAddressId: fulfillmentType === "DELIVERY" && savedAddressId !== "" ? savedAddressId : null,
          items: cart.items.map((item) => ({ foodItemId: item.foodItemId, quantity: item.quantity })),
        }),
      });
      writeCart(null);
      router.push(`/orders?placed=${order.id}`);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Could not place the order.");
    } finally {
      setLoading(false);
    }
  };

  if (!cart) {
    return <StatusMessage kind="empty">Your cart is empty. Add items from a branch menu first.</StatusMessage>;
  }

  return (
    <form className="max-w-xl space-y-4" onSubmit={onSubmit}>
      <h1 className="font-serif text-4xl">Checkout</h1>
      <p className="text-sm text-[var(--muted)]">{cart.branchName}</p>
      <ul className="rounded-[1.5rem] border border-[var(--line)] bg-[var(--paper)] p-5 text-sm">
        {cart.items.map((item) => (
          <li key={item.foodItemId} className="flex justify-between py-1">
            <span>
              {item.quantity} × {item.name}
            </span>
            <span>{formatEtb(item.price * item.quantity)}</span>
          </li>
        ))}
        <li className="mt-3 flex justify-between border-t border-[var(--line)] pt-3 font-medium">
          <span>Subtotal</span>
          <span>{formatEtb(cartTotal(cart))}</span>
        </li>
      </ul>
      <label className="block text-sm">
        Fulfillment
        <select
          className="mt-1 w-full rounded-xl border border-[var(--line)] bg-white px-3 py-2"
          value={fulfillmentType}
          onChange={(event) => setFulfillmentType(event.target.value as "PICKUP" | "DELIVERY")}
        >
          <option value="PICKUP">Pickup</option>
          <option value="DELIVERY">Delivery</option>
        </select>
      </label>
      {fulfillmentType === "DELIVERY" ? (
        addresses.length === 0 ? (
          <StatusMessage kind="empty">Save a delivery address on the account page before ordering delivery.</StatusMessage>
        ) : (
          <label className="block text-sm">
            Saved address
            <select
              className="mt-1 w-full rounded-xl border border-[var(--line)] bg-white px-3 py-2"
              value={savedAddressId}
              onChange={(event) => setSavedAddressId(Number(event.target.value))}
              required
            >
              <option value="">Choose an address</option>
              {addresses.map((address) => (
                <option key={address.id} value={address.id}>
                  {address.label}: {address.streetAddress}
                </option>
              ))}
            </select>
          </label>
        )
      ) : null}
      {error ? <StatusMessage kind="error">{error}</StatusMessage> : null}
      <button
        type="submit"
        disabled={loading || (fulfillmentType === "DELIVERY" && addresses.length === 0)}
        className="rounded-full bg-[var(--clay)] px-5 py-2 text-white disabled:opacity-60"
      >
        {loading ? "Placing order..." : "Place order"}
      </button>
    </form>
  );
}
