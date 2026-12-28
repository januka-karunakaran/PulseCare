"use client";

import { useEffect, useState } from "react";
import { useLocale } from "@/i18n/LocaleContext";
import { FaWifi, FaExclamationTriangle } from "react-icons/fa";

export default function ConnectionStatusBanner() {
  const { t } = useLocale();
  const [online, setOnline] = useState(() =>
    typeof navigator === "undefined" ? true : navigator.onLine
  );
  const [justRestored, setJustRestored] = useState(false);

  useEffect(() => {
    if (typeof window === "undefined") return;

    const handleOffline = () => {
      setOnline(false);
      setJustRestored(false);
    };
    const handleOnline = () => {
      setOnline(true);
      setJustRestored(true);
      window.setTimeout(() => setJustRestored(false), 3500);
    };

    window.addEventListener("offline", handleOffline);
    window.addEventListener("online", handleOnline);
    return () => {
      window.removeEventListener("offline", handleOffline);
      window.removeEventListener("online", handleOnline);
    };
  }, []);

  if (online && !justRestored) return null;

  return (
    <div
      role="status"
      aria-live="polite"
      className="px-4 py-2 text-xs font-medium flex items-center justify-center gap-2"
      style={{
        background: online ? "rgba(16, 185, 129, 0.15)" : "rgba(245, 158, 11, 0.18)",
        borderBottom: `1px solid ${online ? "rgba(16, 185, 129, 0.35)" : "rgba(245, 158, 11, 0.4)"}`,
        color: online ? "#10b981" : "#f59e0b",
      }}
    >
      {online ? (
        <>
          <FaWifi aria-hidden="true" />
          <span>{t("offline.onlineRestored")}</span>
        </>
      ) : (
        <>
          <FaExclamationTriangle aria-hidden="true" />
          <span>{t("offline.offlineBanner")}</span>
        </>
      )}
    </div>
  );
}
