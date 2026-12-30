export function StatusMessage({
  kind,
  children,
}: {
  kind: "loading" | "empty" | "error";
  children: React.ReactNode;
}) {
  const styles = {
    loading: "text-[var(--muted)]",
    empty: "text-[var(--muted)]",
    error: "text-[var(--clay)]",
  };

  return <p className={`border-l-2 border-[var(--line)] py-1 pl-4 text-sm ${styles[kind]}`}>{children}</p>;
}
