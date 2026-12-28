"use client";

import { useState } from "react";
import { useLocale } from "@/i18n/LocaleContext";
import {
  getNotificationPermissionState,
  getServerPushStatus,
  hasUserDeclinedPush,
  markUserDeclinedPush,
  requestPushConsent,
} from "@/utils/pushNotifications";
import { FaBell, FaShieldAlt } from "react-icons/fa";

export default function PushOptInCard() {
  const { t } = useLocale();
  const [permission, setPermission] = useState(() => getNotificationPermissionState());
  const [declined, setDeclined] = useState(() => hasUserDeclinedPush());
  const [statusMessage, setStatusMessage] = useState("");
  const serverStatus = getServerPushStatus();

  const handleEnable = async () => {
    const result = await requestPushConsent();
    setPermission(result.permission);
    if (result.permission !== "granted") {
      setDeclined(true);
    }
    if (result.reason) {
      setStatusMessage(result.reason);
    } else if (result.permission === "denied") {
      setStatusMessage(t("notifications.permissionDenied"));
    }
  };

  const handleDismiss = () => {
    markUserDeclinedPush();
    setDeclined(true);
  };

  return (
    <section
      aria-label="Browser push notification preferences"
      className="rounded-2xl border p-4 mb-6 space-y-2"
      style={{
        background: "var(--surface)",
        borderColor: "var(--border)",
        color: "var(--text)",
      }}
    >
      <div className="flex flex-wrap items-center justify-between gap-2">
        <div className="flex items-center gap-2 font-semibold text-sm">
          <FaBell style={{ color: "var(--cyan)" }} aria-hidden="true" />
          <span>{t("notifications.pushStatus")}</span>
        </div>
        <span className="font-mono text-xs px-2 py-0.5 rounded bg-slate-800 text-amber-300">
          {serverStatus}
        </span>
      </div>

      <p className="text-xs" style={{ color: "var(--text-secondary)" }}>
        Browser Permission: <strong>{permission}</strong>
        {declined && permission !== "granted" ? " (Opt-in dismissed — will not re-prompt)" : ""}
      </p>

      {statusMessage && (
        <p role="status" className="text-xs flex items-center gap-1.5" style={{ color: "var(--amber)" }}>
          <FaShieldAlt aria-hidden="true" />
          <span>{statusMessage}</span>
        </p>
      )}

      {!declined && permission !== "denied" && permission !== "unsupported" && (
        <div className="flex flex-wrap gap-2 pt-1">
          <button
            type="button"
            onClick={handleEnable}
            className="btn btn-primary btn-sm mobile-touch-target"
          >
            {t("notifications.enableBrowserAlerts")}
          </button>
          <button
            type="button"
            onClick={handleDismiss}
            className="btn btn-secondary btn-sm mobile-touch-target"
          >
            {t("common.close")}
          </button>
        </div>
      )}
    </section>
  );
}
