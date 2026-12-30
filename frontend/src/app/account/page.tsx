"use client";

import { FormEvent, useEffect, useState } from "react";
import { RequireAuth } from "@/components/RequireAuth";
import { StatusMessage } from "@/components/StatusMessage";
import { apiRequest, ApiError } from "@/lib/api";
import { Profile, SavedAddress } from "@/lib/types";

export default function AccountPage() {
  return (
    <RequireAuth roles={["CUSTOMER"]}>
      <AccountForm />
    </RequireAuth>
  );
}

function AccountForm() {
  const [profile, setProfile] = useState<Profile | null>(null);
  const [addresses, setAddresses] = useState<SavedAddress[]>([]);
  const [fullName, setFullName] = useState("");
  const [phone, setPhone] = useState("");
  const [label, setLabel] = useState("Home");
  const [streetAddress, setStreetAddress] = useState("");
  const [subCity, setSubCity] = useState("Bole");
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  const load = () => {
    Promise.all([
      apiRequest<Profile>("/api/v1/customers/me"),
      apiRequest<SavedAddress[]>("/api/v1/customers/me/addresses"),
    ])
      .then(([profileResponse, addressResponse]) => {
        setProfile(profileResponse);
        setFullName(profileResponse.fullName ?? "");
        setPhone(profileResponse.phone ?? "");
        setAddresses(addressResponse);
      })
      .catch((err) => setError(err instanceof ApiError ? err.message : "Could not load the account."))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    load();
  }, []);

  const saveProfile = async (event: FormEvent) => {
    event.preventDefault();
    setError(null);
    try {
      const updated = await apiRequest<Profile>("/api/v1/customers/me", {
        method: "PUT",
        body: JSON.stringify({ fullName, phone }),
      });
      setProfile(updated);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Could not save the profile.");
    }
  };

  const saveAddress = async (event: FormEvent) => {
    event.preventDefault();
    setError(null);
    try {
      await apiRequest<SavedAddress>("/api/v1/customers/me/addresses", {
        method: "POST",
        body: JSON.stringify({
          label,
          streetAddress,
          subCity,
          latitude: 8.9942,
          longitude: 38.7865,
          defaultAddress: addresses.length === 0,
        }),
      });
      setStreetAddress("");
      load();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Could not save the address.");
    }
  };

  if (loading) {
    return <StatusMessage kind="loading">Loading account...</StatusMessage>;
  }

  return (
    <section className="grid gap-6 lg:grid-cols-2">
      <form className="space-y-3 rounded-[1.5rem] border border-[var(--line)] bg-[var(--paper)] p-5" onSubmit={saveProfile}>
        <h1 className="font-serif text-3xl">Profile</h1>
        <label className="block text-sm">
          Full name
          <input className="mt-1 w-full rounded-xl border border-[var(--line)] px-3 py-2" value={fullName} onChange={(event) => setFullName(event.target.value)} required />
        </label>
        <label className="block text-sm">
          Phone
          <input className="mt-1 w-full rounded-xl border border-[var(--line)] px-3 py-2" value={phone} onChange={(event) => setPhone(event.target.value)} required />
        </label>
        <button type="submit" className="rounded-full bg-[var(--clay)] px-4 py-2 text-white">
          Save profile
        </button>
        {profile?.fullName ? <p className="text-sm text-[var(--muted)]">Saved as {profile.fullName}</p> : null}
      </form>
      <div className="space-y-4">
        <form className="space-y-3 rounded-[1.5rem] border border-[var(--line)] bg-[var(--paper)] p-5" onSubmit={saveAddress}>
          <h2 className="font-serif text-3xl">Saved addresses</h2>
          <input className="w-full rounded-xl border border-[var(--line)] px-3 py-2" value={label} onChange={(event) => setLabel(event.target.value)} placeholder="Label" required />
          <input className="w-full rounded-xl border border-[var(--line)] px-3 py-2" value={streetAddress} onChange={(event) => setStreetAddress(event.target.value)} placeholder="Street address" required />
          <input className="w-full rounded-xl border border-[var(--line)] px-3 py-2" value={subCity} onChange={(event) => setSubCity(event.target.value)} placeholder="Sub-city" required />
          <button type="submit" className="rounded-full bg-[var(--clay)] px-4 py-2 text-white">
            Add address
          </button>
        </form>
        {addresses.length === 0 ? (
          <StatusMessage kind="empty">No saved addresses yet.</StatusMessage>
        ) : (
          <ul className="space-y-2">
            {addresses.map((address) => (
              <li key={address.id} className="rounded-xl border border-[var(--line)] bg-[var(--paper)] px-4 py-3 text-sm">
                {address.label}: {address.streetAddress}, {address.subCity}
              </li>
            ))}
          </ul>
        )}
      </div>
      {error ? <StatusMessage kind="error">{error}</StatusMessage> : null}
    </section>
  );
}
