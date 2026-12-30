"use client";

import Link from "next/link";
import { useParams } from "next/navigation";
import { useMemo, useState } from "react";
import { PageHeader } from "@/components/PageHeader";
import { StatusMessage } from "@/components/StatusMessage";
import { useResource } from "@/hooks/useResource";
import { apiRequest, formatEtb } from "@/lib/api";
import { occupancyLabel } from "@/lib/labels";
import { Branch, MenuItem } from "@/lib/types";
import { useAuthStore } from "@/store/authStore";
import { useCartStore } from "@/store/cartStore";

export default function BranchMenuPage() {
  const params = useParams<{ id: string }>();
  const user = useAuthStore((state) => state.user);
  const addItem = useCartStore((state) => state.addItem);
  const cartBranchId = useCartStore((state) => state.branchId);
  const cartCount = useCartStore((state) => state.items.reduce((sum, item) => sum + item.quantity, 0));
  const [vegetarianOnly, setVegetarianOnly] = useState(false);

  const page = useResource(async () => {
    const [branch, menu] = await Promise.all([
      apiRequest<Branch>(`/api/v1/branches/${params.id}`),
      apiRequest<MenuItem[]>(`/api/v1/branches/${params.id}/menu`),
    ]);
    return { branch, menu };
  }, [params.id]);

  const grouped = useMemo(() => {
    const items = (page.data?.menu ?? []).filter((item) => (vegetarianOnly ? item.vegetarian : true));
    return items.reduce<Record<string, MenuItem[]>>((groups, item) => {
      groups[item.categoryName] = groups[item.categoryName] ? [...groups[item.categoryName], item] : [item];
      return groups;
    }, {});
  }, [page.data, vegetarianOnly]);

  if (page.status === "loading") {
    return <StatusMessage kind="loading">Loading menu...</StatusMessage>;
  }
  if (page.status === "error") {
    return <StatusMessage kind="error">{page.error}</StatusMessage>;
  }
  if (!page.data) {
    return <StatusMessage kind="empty">This branch was not found.</StatusMessage>;
  }

  const { branch, menu } = page.data;

  return (
    <section>
      <PageHeader
        eyebrow={branch.address}
        title={branch.branchName}
        description={`${branch.openTime.slice(0, 5)}–${branch.closeTime.slice(0, 5)} · ${occupancyLabel(branch.occupancyLevel, branch.active)}`}
      />
      {!branch.active ? <StatusMessage kind="empty">This branch is paused and is not taking orders.</StatusMessage> : null}
      <div className="mb-6 flex items-center justify-between gap-4 text-sm">
        <label className="flex items-center gap-2">
          <input type="checkbox" checked={vegetarianOnly} onChange={(event) => setVegetarianOnly(event.target.checked)} />
          Vegetarian only
        </label>
        {cartCount > 0 && cartBranchId === branch.branchId ? (
          <Link href="/cart" className="text-[var(--clay)]">
            Review cart ({cartCount})
          </Link>
        ) : null}
      </div>
      {menu.length === 0 ? <StatusMessage kind="empty">This branch has no menu items yet.</StatusMessage> : null}
      {Object.keys(grouped).length === 0 && menu.length > 0 ? (
        <StatusMessage kind="empty">No vegetarian items match this filter.</StatusMessage>
      ) : null}
      <div className="space-y-10">
        {Object.entries(grouped).map(([category, items]) => (
          <section key={category}>
            <h2 className="font-serif text-2xl">{category}</h2>
            <div className="mt-2">
              {items.map((item) => (
                <article key={item.foodItemId} className="menu-row">
                  <div>
                    <h3 className="font-medium">{item.name}</h3>
                    <p className="mt-1 text-sm text-[var(--muted)]">{item.description}</p>
                    <p className="mt-1 text-xs text-[var(--gold)]">
                      {item.vegetarian ? "Vegetarian" : "Contains meat or dairy"}
                      {item.spicy ? " · Spicy" : ""}
                      {!item.available ? " · Unavailable" : ""}
                    </p>
                  </div>
                  <div className="text-right">
                    <p>{formatEtb(item.price)}</p>
                    {user?.role === "CUSTOMER" && branch.active && item.available ? (
                      <button
                        type="button"
                        className="mt-2 text-sm text-[var(--clay)]"
                        onClick={() =>
                          addItem(branch.branchId, branch.branchName, {
                            foodItemId: item.foodItemId,
                            name: item.name,
                            price: item.price,
                          })
                        }
                      >
                        Add
                      </button>
                    ) : null}
                  </div>
                </article>
              ))}
            </div>
          </section>
        ))}
      </div>
    </section>
  );
}
