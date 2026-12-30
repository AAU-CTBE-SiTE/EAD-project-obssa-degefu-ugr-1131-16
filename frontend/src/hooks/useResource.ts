"use client";

import { useCallback, useEffect, useReducer } from "react";
import { ApiError } from "@/lib/api";

type ResourceState<T> = {
  status: "loading" | "ready" | "error";
  data: T | null;
  error: string | null;
};

type ResourceAction<T> =
  | { type: "load" }
  | { type: "success"; data: T }
  | { type: "fail"; error: string };

function resourceReducer<T>(state: ResourceState<T>, action: ResourceAction<T>): ResourceState<T> {
  switch (action.type) {
    case "load":
      return { ...state, status: "loading", error: null };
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

  const reload = useCallback(async () => {
    dispatch({ type: "load" });
    try {
      const data = await loader();
      dispatch({ type: "success", data });
    } catch (error) {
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

  return { ...state, reload };
}
