export function StatusMessage({
  kind,
  children,
}: {
  kind: "loading" | "empty" | "error";
  children: React.ReactNode;
}) {
  const styles = {
    loading: "border-[var(--line)] bg-[var(--paper)] text-[var(--muted)]",
    empty: "border-[var(--line)] bg-[var(--paper)] text-[var(--muted)]",
    error: "border-[var(--clay)] bg-[#f8e8e2] text-[var(--clay)]",
  };

  return (
    <div className={`rounded-2xl border px-4 py-5 text-sm ${styles[kind]}`}>
      {children}
    </div>
  );
}
