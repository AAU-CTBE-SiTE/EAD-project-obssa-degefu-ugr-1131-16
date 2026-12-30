"use client";

import Link from "next/link";
import { useEffect, useState } from "react";
import { StatusMessage } from "@/components/StatusMessage";
import { apiRequest, ApiError } from "@/lib/api";
import { Branch, PageResponse } from "@/lib/types";

export default function BranchesPage() {
  const [branches, setBranches] = useState<Branch[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    apiRequest<PageResponse<Branch>>("/api/v1/branches?size=20")
      .then((page) => setBranches(page.content))
      .catch((err) => setError(err instanceof ApiError ? err.message : "Could not load branches."))
      .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return <StatusMessage kind="loading">Loading branches...</StatusMessage>;
  }
  if (error) {
    return <StatusMessage kind="error">{error}</StatusMessage>;
  }
  if (branches.length === 0) {
    return <StatusMessage kind="empty">No branches are available yet.</StatusMessage>;
  }

  return (
    <section>
      <h1 className="font-serif text-4xl">Branches</h1>
      <p className="mt-2 text-sm text-[var(--muted)]">Open a branch to see its live menu.</p>
      <div className="mt-6 grid gap-4 md:grid-cols-2">
        {branches.map((branch) => (
          <Link
            key={branch.branchId}
            href={`/branches/${branch.branchId}`}
            className="rounded-[1.5rem] border border-[var(--line)] bg-[var(--paper)] p-5"
          >
            <div className="flex items-start justify-between gap-3">
              <h2 className="font-serif text-2xl">{branch.branchName}</h2>
              <span className="text-xs uppercase tracking-wide text-[var(--gold)]">
                {branch.active ? branch.occupancyLevel : "Paused"}
              </span>
            </div>
            <p className="mt-2 text-sm text-[var(--muted)]">{branch.address}</p>
            <p className="mt-3 text-sm">
              {branch.openTime.slice(0, 5)} – {branch.closeTime.slice(0, 5)}
            </p>
          </Link>
        ))}
      </div>
    </section>
  );
}
