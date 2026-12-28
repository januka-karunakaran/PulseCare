"use client";

import { useCallback, useEffect, useRef, useState } from "react";

export function useUnsavedChangesWarning(isDirty) {
  useEffect(() => {
    if (typeof window === "undefined" || !isDirty) return;

    const handleBeforeUnload = (event) => {
      event.preventDefault();
      event.returnValue = "";
    };

    window.addEventListener("beforeunload", handleBeforeUnload);
    return () => window.removeEventListener("beforeunload", handleBeforeUnload);
  }, [isDirty]);
}

export function useSingleSubmit(asyncHandler) {
  const inFlightRef = useRef(false);
  const [submitting, setSubmitting] = useState(false);

  const run = useCallback(
    async (...args) => {
      if (inFlightRef.current) return undefined;
      inFlightRef.current = true;
      setSubmitting(true);
      try {
        return await asyncHandler(...args);
      } finally {
        inFlightRef.current = false;
        setSubmitting(false);
      }
    },
    [asyncHandler]
  );

  return { submitting, run };
}
