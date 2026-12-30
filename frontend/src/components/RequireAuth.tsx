"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { useAuth } from "@/context/AuthContext";
import { UserRole } from "@/lib/types";
import { StatusMessage } from "@/components/StatusMessage";

export function RequireAuth({
  roles,
  children,
}: {
  roles?: UserRole[];
  children: React.ReactNode;
}) {
  const { user, ready } = useAuth();
  const router = useRouter();

  useEffect(() => {
    if (!ready) {
      return;
    }
    if (!user) {
      router.replace("/login");
      return;
    }
    if (roles && !roles.includes(user.role)) {
      router.replace("/branches");
    }
  }, [ready, user, roles, router]);

  if (!ready) {
    return <StatusMessage kind="loading">Checking your session...</StatusMessage>;
  }
  if (!user || (roles && !roles.includes(user.role))) {
    return <StatusMessage kind="loading">Redirecting...</StatusMessage>;
  }
  return <>{children}</>;
}
