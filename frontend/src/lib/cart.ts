import { CartItem, CartState } from "@/lib/types";

const CART_KEY = "ferfer-tera-cart";

export function readCart(): CartState | null {
  if (typeof window === "undefined") {
    return null;
  }
  const raw = window.localStorage.getItem(CART_KEY);
  if (!raw) {
    return null;
  }
  try {
    return JSON.parse(raw) as CartState;
  } catch {
    return null;
  }
}

export function writeCart(cart: CartState | null): void {
  if (typeof window === "undefined") {
    return;
  }
  if (!cart || cart.items.length === 0) {
    window.localStorage.removeItem(CART_KEY);
    return;
  }
  window.localStorage.setItem(CART_KEY, JSON.stringify(cart));
}

export function addCartItem(branchId: number, branchName: string, item: CartItem): CartState {
  const current = readCart();
  const cart: CartState =
    current && current.branchId === branchId
      ? current
      : { branchId, branchName, items: [] };

  const existing = cart.items.find((entry) => entry.foodItemId === item.foodItemId);
  if (existing) {
    existing.quantity += item.quantity;
  } else {
    cart.items.push(item);
  }
  writeCart(cart);
  return cart;
}

export function cartTotal(cart: CartState | null): number {
  if (!cart) {
    return 0;
  }
  return cart.items.reduce((sum, item) => sum + item.price * item.quantity, 0);
}
