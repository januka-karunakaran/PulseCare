const PUSH_DECLINED_KEY = "pulsecare.push.declined";

export function isPushSupported() {
  return (
    typeof window !== "undefined" &&
    "Notification" in window &&
    "serviceWorker" in navigator
  );
}

export function getNotificationPermissionState() {
  if (typeof window === "undefined" || !("Notification" in window)) {
    return "unsupported";
  }
  return window.Notification.permission;
}

export function hasUserDeclinedPush() {
  if (typeof window === "undefined") return false;
  return localStorage.getItem(PUSH_DECLINED_KEY) === "true";
}

export function markUserDeclinedPush() {
  if (typeof window === "undefined") return;
  localStorage.setItem(PUSH_DECLINED_KEY, "true");
}

export function getServerPushStatus() {
  const vapidKey =
    typeof process !== "undefined" ? process.env.NEXT_PUBLIC_VAPID_PUBLIC_KEY : "";
  return vapidKey && vapidKey.trim().length > 0 ? "CONFIGURED" : "NOT_CONFIGURED";
}

/**
 * Requests browser notification permission strictly from an explicit user action.
 * Never re-prompts if permission is already denied or previously declined.
 * Fails closed with NOT_CONFIGURED when server VAPID key is absent.
 */
export async function requestPushConsent() {
  if (!isPushSupported()) {
    return { ok: false, permission: "unsupported", serverPushStatus: getServerPushStatus() };
  }

  const current = getNotificationPermissionState();
  if (current === "denied" || hasUserDeclinedPush()) {
    return { ok: false, permission: "denied", serverPushStatus: getServerPushStatus() };
  }

  const permission =
    current === "granted" ? "granted" : await window.Notification.requestPermission();

  if (permission !== "granted") {
    markUserDeclinedPush();
    return { ok: false, permission, serverPushStatus: getServerPushStatus() };
  }

  const serverPushStatus = getServerPushStatus();
  if (serverPushStatus !== "CONFIGURED") {
    return {
      ok: false,
      permission,
      serverPushStatus: "NOT_CONFIGURED",
      reason: "Browser permission granted, but Web Push VAPID server configuration is NOT_CONFIGURED.",
    };
  }

  return { ok: true, permission, serverPushStatus: "CONFIGURED" };
}
