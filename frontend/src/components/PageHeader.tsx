export function PageHeader({
  eyebrow,
  title,
  description,
}: {
  eyebrow?: string;
  title: string;
  description?: string;
}) {
  return (
    <header className="mb-8 max-w-2xl">
      {eyebrow ? <p className="text-xs uppercase tracking-[0.22em] text-[var(--gold)]">{eyebrow}</p> : null}
      <h1 className="mt-2 font-serif text-3xl leading-tight sm:text-4xl">{title}</h1>
      {description ? <p className="mt-3 text-sm leading-6 text-[var(--muted)]">{description}</p> : null}
    </header>
  );
}
