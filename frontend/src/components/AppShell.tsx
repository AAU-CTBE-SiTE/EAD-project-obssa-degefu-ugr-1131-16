"use client";

import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { useEffect, useState } from "react";
import { apiRequest } from "@/lib/api";
import { Profile } from "@/lib/types";
import { useAuthStore } from "@/store/authStore";
import { useCartStore } from "@/store/cartStore";

export function AppShell({ children }: { children: React.ReactNode }) {
  const user = useAuthStore((state) => state.user);
  const status = useAuthStore((state) => state.status);
  const logout = useAuthStore((state) => state.logout);
  const itemCount = useCartStore((state) => state.items.reduce((sum, item) => sum + item.quantity, 0));
  const pathname = usePathname();
  const router = useRouter();
  const [profileName, setProfileName] = useState<string | null>(null);

  useEffect(() => {
    if (user?.role !== "CUSTOMER") {
      setProfileName(null);
      return;
    }
    let cancelled = false;
    apiRequest<Profile>("/api/v1/customers/me")
      .then((profile) => {
        if (!cancelled) {
          setProfileName(profile.fullName);
        }
      })
      .catch(() => {
        if (!cancelled) {
          setProfileName(null);
        }
      });
    return () => {
      cancelled = true;
    };
  }, [user]);

  const links = [
    { href: "/branches", label: "Branches", show: true },
    {
      href: "/order",
      label: itemCount ? `Your order (${itemCount})` : "Your order",
      show: !user || user.role === "CUSTOMER",
    },
    { href: "/orders", label: "Orders", show: user?.role === "CUSTOMER" },
    { href: "/payments", label: "Payments", show: user?.role === "CUSTOMER" },
    { href: "/staff", label: "Kitchen", show: user?.role === "STAFF" || user?.role === "ADMIN" },
    { href: "/assistant", label: "Chat", show: user?.role !== "DRIVER" },
  ];

  const profileHref = user?.role === "CUSTOMER" ? "/account" : user?.role === "DRIVER" ? "/driver" : "/staff";
  const profileLabel = profileName || user?.email.split("@")[0] || "Profile";

  return (
    <div className="min-h-screen">
      <header className="border-b border-[var(--line)]">
        <div className="mx-auto flex max-w-6xl items-end justify-between gap-6 px-5 py-5">
          <Link href="/" className="block shrink-0">
            <span className="font-serif text-3xl leading-none whitespace-nowrap">Ferfer Tera</span>
            <span className="mt-1 block text-[11px] uppercase tracking-[0.2em] text-[var(--gold)]">
              Addis Ababa
            </span>
          </Link>
          <nav className="flex flex-wrap items-center justify-end gap-x-4 gap-y-2 text-sm">
            {links
              .filter((link) => link.show)
              .map((link) => (
                <Link
                  key={link.href}
                  href={link.href}
                  className={pathname === link.href || pathname.startsWith(`${link.href}/`) ? "text-[var(--clay)]" : "text-[var(--muted)]"}
                >
                  {link.label}
                </Link>
              ))}
            {status === "checking" ? (
              <span className="text-[var(--muted)]">Session</span>
            ) : status === "signedIn" && user ? (
              <>
                <Link
                  href={profileHref}
                  className={pathname === profileHref ? "text-[var(--clay)]" : "text-[var(--ink)]"}
                >
                  {profileLabel}
                </Link>
                <button
                  type="button"
                  className="text-[var(--muted)]"
                  onClick={async () => {
                    await logout();
                    router.push("/login");
                  }}
                >
                  Log out
                </button>
              </>
            ) : (
              <Link href="/login" className="text-[var(--ink)]">
                Sign in
              </Link>
            )}
          </nav>
        </div>
      </header>
      <main className="mx-auto max-w-6xl px-5 py-10">{children}</main>
      {user?.role !== "DRIVER" && pathname !== "/assistant" ? (
        <Link
          href="/assistant"
          className="fixed bottom-5 right-5 bg-[var(--ink)] px-4 py-3 text-sm text-[var(--paper)] shadow-sm"
        >
          Chat
        </Link>
      ) : null}
      <footer className="border-t border-[var(--line)]">
        <div className="mx-auto flex max-w-6xl justify-between px-5 py-6 text-xs text-[var(--muted)]">
          <span>Ferfer Tera Restaurant</span>
          <span>Pickup and delivery across Addis Ababa</span>
        </div>
      </footer>
    </div>
  );
}
