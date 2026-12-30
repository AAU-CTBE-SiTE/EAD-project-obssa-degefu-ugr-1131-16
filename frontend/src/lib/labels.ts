export function occupancyLabel(level: string, active: boolean): string {
  if (!active) {
    return "Paused";
  }
  if (level === "HIGH") {
    return "Busy";
  }
  if (level === "MEDIUM") {
    return "Steady";
  }
  return "Quiet";
}

export function statusLabel(status: string): string {
  return status
    .toLowerCase()
    .split("_")
    .map((part) => part.charAt(0).toUpperCase() + part.slice(1))
    .join(" ");
}
