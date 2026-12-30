"use client";

import { useEffect } from "react";
import { usePathname } from "next/navigation";
import { AssistantChat } from "@/components/AssistantChat";
import { useAuthStore } from "@/store/authStore";
import { useChatStore } from "@/store/chatStore";

export function ChatDock() {
  const role = useAuthStore((state) => state.user?.role);
  const status = useAuthStore((state) => state.status);
  const open = useChatStore((state) => state.open);
  const dispatch = useChatStore((state) => state.dispatch);
  const pathname = usePathname();

  useEffect(() => {
    if (status === "guest") {
      dispatch({ type: "reset" });
    }
  }, [status, dispatch]);

  if (status === "checking" || role === "DRIVER" || pathname === "/assistant") {
    return null;
  }

  return (
    <div className="fixed bottom-5 right-5 z-40 flex flex-col items-end gap-3">
      {open ? <AssistantChat layout="dock" /> : null}
      {open ? null : (
        <button
          type="button"
          className="bg-[var(--ink)] px-4 py-3 text-sm text-[var(--paper)] shadow-sm"
          onClick={() => dispatch({ type: "open" })}
        >
          Chat
        </button>
      )}
    </div>
  );
}
