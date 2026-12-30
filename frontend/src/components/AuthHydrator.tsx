"use client";

import { useEffect } from "react";
import { useAuthStore } from "@/store/authStore";
import { useCartStore } from "@/store/cartStore";

export function AuthHydrator({ children }: { children: React.ReactNode }) {
  const hydrate = useAuthStore((state) => state.hydrate);

  useEffect(() => {
    void Promise.resolve(useCartStore.persist.rehydrate()).then(() => {
      useCartStore.getState().markHydrated();
    });
    void hydrate();
  }, [hydrate]);

  return <>{children}</>;
}
