"use client";

import { FormEvent, useEffect, useReducer } from "react";
import { PageHeader } from "@/components/PageHeader";
import { RequireAuth } from "@/components/RequireAuth";
import { StatusMessage } from "@/components/StatusMessage";
import { useResource } from "@/hooks/useResource";
import { apiRequest, ApiError } from "@/lib/api";
import { Profile, SavedAddress } from "@/lib/types";

type AccountState = {
  fullName: string;
  phone: string;
  label: string;
  streetAddress: string;
  subCity: string;
  error: string | null;
  notice: string | null;
};

type AccountAction =
  | { type: "hydrate"; profile: Profile }
  | { type: "field"; field: keyof Omit<AccountState, "error" | "notice">; value: string }
  | { type: "fail"; error: string }
  | { type: "notice"; notice: string };

function accountReducer(state: AccountState, action: AccountAction): AccountState {
  switch (action.type) {
    case "hydrate":
      return {
        ...state,
        fullName: action.profile.fullName ?? "",
        phone: action.profile.phone ?? "",
      };
    case "field":
      return { ...state, [action.field]: action.value };
    case "fail":
      return { ...state, error: action.error, notice: null };
    case "notice":
      return { ...state, notice: action.notice, error: null };
  }
}

export default function AccountPage() {
  return (
    <RequireAuth roles={["CUSTOMER"]}>
      <AccountForm />
    </RequireAuth>
  );
}

function AccountForm() {
  const account = useResource(async () => {
    const [profile, addresses] = await Promise.all([
      apiRequest<Profile>("/api/v1/customers/me"),
      apiRequest<SavedAddress[]>("/api/v1/customers/me/addresses"),
    ]);
    return { profile, addresses };
  }, []);
  const [state, dispatch] = useReducer(accountReducer, {
    fullName: "",
    phone: "",
    label: "Home",
    streetAddress: "",
    subCity: "Bole",
    error: null,
    notice: null,
  });

  useEffect(() => {
    if (account.data?.profile) {
      dispatch({ type: "hydrate", profile: account.data.profile });
    }
  }, [account.data]);

  const saveProfile = async (event: FormEvent) => {
    event.preventDefault();
    try {
      await apiRequest<Profile>("/api/v1/customers/me", {
        method: "PUT",
        body: JSON.stringify({ fullName: state.fullName, phone: state.phone }),
      });
      dispatch({ type: "notice", notice: "Profile saved." });
      await account.reload();
    } catch (error) {
      dispatch({ type: "fail", error: error instanceof ApiError ? error.message : "Could not save the profile." });
    }
  };

  const saveAddress = async (event: FormEvent) => {
    event.preventDefault();
    try {
      await apiRequest<SavedAddress>("/api/v1/customers/me/addresses", {
        method: "POST",
        body: JSON.stringify({
          label: state.label,
          streetAddress: state.streetAddress,
          subCity: state.subCity,
          latitude: 8.9942,
          longitude: 38.7865,
          defaultAddress: (account.data?.addresses.length ?? 0) === 0,
        }),
      });
      dispatch({ type: "field", field: "streetAddress", value: "" });
      dispatch({ type: "notice", notice: "Address saved." });
      await account.reload();
    } catch (error) {
      dispatch({ type: "fail", error: error instanceof ApiError ? error.message : "Could not save the address." });
    }
  };

  if (account.status === "loading") {
    return <StatusMessage kind="loading">Loading account...</StatusMessage>;
  }
  if (account.status === "error") {
    return <StatusMessage kind="error">{account.error}</StatusMessage>;
  }

  return (
    <section className="grid gap-12 lg:grid-cols-2">
      <form className="space-y-4" onSubmit={saveProfile}>
        <PageHeader title="Profile" description="Name and phone are used for pickup and delivery." />
        <label className="block text-sm">
          Full name
          <input className="mt-2 w-full border-b border-[var(--line)] bg-transparent py-2" value={state.fullName} onChange={(event) => dispatch({ type: "field", field: "fullName", value: event.target.value })} required />
        </label>
        <label className="block text-sm">
          Phone
          <input className="mt-2 w-full border-b border-[var(--line)] bg-transparent py-2" value={state.phone} onChange={(event) => dispatch({ type: "field", field: "phone", value: event.target.value })} required />
        </label>
        <button type="submit" className="bg-[var(--ink)] px-4 py-2 text-sm text-[var(--paper)]">
          Save profile
        </button>
      </form>
      <div>
        <h2 className="font-serif text-2xl">Saved addresses</h2>
        <form className="mt-4 space-y-3" onSubmit={saveAddress}>
          <input className="w-full border-b border-[var(--line)] bg-transparent py-2" value={state.label} onChange={(event) => dispatch({ type: "field", field: "label", value: event.target.value })} placeholder="Label" required />
          <input className="w-full border-b border-[var(--line)] bg-transparent py-2" value={state.streetAddress} onChange={(event) => dispatch({ type: "field", field: "streetAddress", value: event.target.value })} placeholder="Street address" required />
          <input className="w-full border-b border-[var(--line)] bg-transparent py-2" value={state.subCity} onChange={(event) => dispatch({ type: "field", field: "subCity", value: event.target.value })} placeholder="Sub-city" required />
          <button type="submit" className="text-sm text-[var(--clay)]">
            Add address
          </button>
        </form>
        {(account.data?.addresses.length ?? 0) === 0 ? (
          <div className="mt-4">
            <StatusMessage kind="empty">No saved addresses yet.</StatusMessage>
          </div>
        ) : (
          <ul className="mt-4 divide-y divide-[var(--line)] border-y border-[var(--line)] text-sm">
            {account.data?.addresses.map((address) => (
              <li key={address.id} className="py-3">
                {address.label}: {address.streetAddress}, {address.subCity}
              </li>
            ))}
          </ul>
        )}
      </div>
      {state.error ? <StatusMessage kind="error">{state.error}</StatusMessage> : null}
      {state.notice ? <StatusMessage kind="empty">{state.notice}</StatusMessage> : null}
    </section>
  );
}
