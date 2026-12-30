import Link from "next/link";

export default function HomePage() {
  return (
    <section className="grid gap-8 lg:grid-cols-[1.2fr_0.8fr]">
      <div className="rounded-[2rem] bg-[var(--ink)] px-8 py-12 text-[var(--paper)]">
        <p className="text-sm uppercase tracking-[0.25em] text-[var(--gold)]">Addis Ababa firfir house</p>
        <h1 className="mt-4 font-serif text-5xl leading-tight">Ferfer Tera Restaurant</h1>
        <p className="mt-4 max-w-xl text-base text-[#f0e2d2]">
          Choose a branch, order from the live menu, pay, and follow the order from the kitchen to pickup or delivery.
        </p>
        <div className="mt-8 flex flex-wrap gap-3">
          <Link href="/branches" className="rounded-full bg-[var(--clay)] px-5 py-2 text-white">
            See branches
          </Link>
          <Link href="/login" className="rounded-full border border-[#f0e2d2] px-5 py-2">
            Sign in
          </Link>
        </div>
      </div>
      <div className="rounded-[2rem] border border-[var(--line)] bg-[var(--paper)] p-8">
        <h2 className="font-serif text-2xl">What you can do here</h2>
        <ul className="mt-4 space-y-3 text-sm text-[var(--muted)]">
          <li>Browse every branch and its current menu.</li>
          <li>Place a pickup or delivery order as a customer.</li>
          <li>Pay with cash at pickup or simulated online checkout.</li>
          <li>Ask the assistant about branches, menus, and orders.</li>
        </ul>
      </div>
    </section>
  );
}
