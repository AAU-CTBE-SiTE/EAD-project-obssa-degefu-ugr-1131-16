export function StatusMessage({
  kind,
  children,
}: {
  kind: "loading" | "empty" | "error" | "success";
  children: React.ReactNode;
}) {
  const styles = {
    loading: "text-[var(--muted)]",
    empty: "text-[var(--muted)]",
    error: "text-[var(--clay)]",
    success: "text-[var(--leaf)]",
  };

  return (
    <p className={`border-l-2 border-[var(--line)] py-1 pl-4 text-sm ${styles[kind]}`} role={kind === "error" ? "alert" : "status"}>
      {kind === "loading" ? (
        <span className="inline-flex items-center gap-2">
          {children}
          <span className="waiting-dots" aria-hidden="true">
            <span />
            <span />
            <span />
          </span>
        </span>
      ) : (
        children
      )}
    </p>
  );
}
