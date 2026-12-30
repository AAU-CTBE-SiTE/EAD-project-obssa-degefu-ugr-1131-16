"use client";

import { AssistantChat } from "@/components/AssistantChat";
import { RequireAuth } from "@/components/RequireAuth";

export default function AssistantPage() {
  return (
    <RequireAuth roles={["CUSTOMER", "STAFF", "ADMIN"]}>
      <AssistantChat layout="page" />
    </RequireAuth>
  );
}
