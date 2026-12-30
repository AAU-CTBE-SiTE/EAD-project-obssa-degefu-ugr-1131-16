"use client";

import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { useAuth } from "@/context/AuthContext";

export function AppShell({ children }: { children: React.ReactNode }) {
  const { user, ready, logout } = useAuth();
  const pathname = usePathname();
  const router = useRouter();

  const links = [
    { href: "/branches", label: "Branches", show: true },
    { href: "/orders", label: "My orders", show: user?.role === "CUSTOMER" },
    { href: "/account", label: "Account", show: user?.role === "CUSTOMER" },
    { href: "/staff", label: "Staff desk", show: user?.role === "STAFF" || user?.role === "ADMIN" },
    { href: "/assistant", label: "Assistant", show: Boolean(user) && user?.role !== "DRIVER" },
  ];

  return (
    <div className="min-h-screen">
      <header className="border-b border-[var(--line)] bg-[var(--paper)]">
        <div className="mx-auto flex max-w-6xl items-center justify-between gap-4 px-4 py-4">
          <Link href="/" className="font-serif text-2xl text-[var(--ink)]">
            Ferfer Tera
          </Link>
          <nav className="flex flex-wrap items-center gap-3 text-sm">
            {links
              .filter((link) => link.show)
              .map((link) => (
                <Link
                  key={link.href}
                  href={link.href}
                  className={pathname === link.href ? "text-[var(--clay)]" : "text-[var(--muted)]"}
                >
                  {link.label}
                </Link>
              ))}
            {ready && user ? (
              <button
                type="button"
                className="rounded-full border border-[var(--line)] px-3 py-1"
                onClick={async () => {
                  await logout();
                  router.push("/login");
                }}
              >
                Log out
              </button>
            ) : (
              <Link href="/login" className="rounded-full bg-[var(--clay)] px-3 py-1 text-white">
                Sign in
              </Link>
            )}
          </nav>
        </div>
      </header>
      <main className="mx-auto max-w-6xl px-4 py-8">{children}</main>
    </div>
  );
}
