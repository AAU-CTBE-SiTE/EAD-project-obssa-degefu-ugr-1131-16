"use client";

import { PageHeader } from "@/components/PageHeader";
import { RequireAuth } from "@/components/RequireAuth";
import { StatusMessage } from "@/components/StatusMessage";

export default function DriverPage() {
  return (
    <RequireAuth roles={["DRIVER"]}>
      <PageHeader
        title="Driver"
        description="Driver delivery screens are not part of this frontend slice."
      />
      <StatusMessage kind="empty">
        Staff can still move delivery orders from the kitchen desk until a driver workflow is added.
      </StatusMessage>
    </RequireAuth>
  );
}
