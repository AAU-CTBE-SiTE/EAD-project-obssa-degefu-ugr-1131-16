"use client";

import { useCallback, useEffect, useReducer, useRef, useState } from "react";
import { ApiError } from "@/lib/api";

type ResourceState<T> = {
  status: "loading" | "ready" | "error";
  data: T | null;
  error: string | null;
};

type ResourceAction<T> =
  | { type: "load" }
  | { type: "reset" }
  | { type: "success"; data: T }
  | { type: "fail"; error: string };

function resourceReducer<T>(state: ResourceState<T>, action: ResourceAction<T>): ResourceState<T> {
  switch (action.type) {
    case "load":
      return { ...state, status: state.data ? "ready" : "loading", error: null };
    case "reset":
      return { status: "loading", data: null, error: null };
    case "success":
      return { status: "ready", data: action.data, error: null };
    case "fail":
      return { status: "error", data: null, error: action.error };
  }
}

export function useResource<T>(loader: () => Promise<T>, deps: unknown[] = []) {
  const [state, dispatch] = useReducer(resourceReducer<T>, {
    status: "loading",
    data: null,
    error: null,
  });

  const depsKey = JSON.stringify(deps);
  const requestId = useRef(0);
  const [activeKey, setActiveKey] = useState(depsKey);
  const queryChanged = activeKey !== depsKey;

  if (queryChanged) {
    requestId.current += 1;
    setActiveKey(depsKey);
    dispatch({ type: "reset" });
  }

  const reload = useCallback(async () => {
    const id = ++requestId.current;
    dispatch({ type: "load" });
    try {
      const data = await loader();
      if (id !== requestId.current) {
        return;
      }
      dispatch({ type: "success", data });
    } catch (error) {
      if (id !== requestId.current) {
        return;
      }
      dispatch({
        type: "fail",
        error: error instanceof ApiError ? error.message : "Could not load this page.",
      });
    }
    // The caller owns the dependency list for the loader.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, deps);

  useEffect(() => {
    void reload();
  }, [reload]);

  if (queryChanged) {
    return { status: "loading" as const, data: null, error: null, reload };
  }

  return { ...state, reload };
}
