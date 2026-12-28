const PREFS_KEY = "pulsecare.preferences";
const DRAFT_PREFIX = "pulsecare.draft.";
const DRAFT_TTL_MS = 15 * 60 * 1000;

const FORBIDDEN_DRAFT_KEYS = new Set([
  "password",
  "token",
  "accessToken",
  "refreshToken",
  "otp",
  "ssn",
  "nic",
  "diagnosis",
  "prescription",
  "labResult",
  "clinicalNotes",
  "medicalRecord",
]);

export function loadNonSensitivePreferences() {
  if (typeof window === "undefined") {
    return { language: "en", remindersEnabled: true, reducedMotion: false };
  }
  try {
    const raw = JSON.parse(localStorage.getItem(PREFS_KEY) || "{}");
    return {
      language: typeof raw.language === "string" ? raw.language : "en",
      remindersEnabled: raw.remindersEnabled !== false,
      reducedMotion: Boolean(raw.reducedMotion),
    };
  } catch {
    return { language: "en", remindersEnabled: true, reducedMotion: false };
  }
}

export function saveNonSensitivePreferences(partial) {
  if (typeof window === "undefined") return;
  const current = loadNonSensitivePreferences();
  const next = {
    language: typeof partial.language === "string" ? partial.language : current.language,
    remindersEnabled:
      typeof partial.remindersEnabled === "boolean"
        ? partial.remindersEnabled
        : current.remindersEnabled,
    reducedMotion:
      typeof partial.reducedMotion === "boolean" ? partial.reducedMotion : current.reducedMotion,
  };
  localStorage.setItem(PREFS_KEY, JSON.stringify(next));
  return next;
}

function sanitizeDraftPayload(data) {
  if (!data || typeof data !== "object") return {};
  const clean = {};
  for (const [key, value] of Object.entries(data)) {
    if (!FORBIDDEN_DRAFT_KEYS.has(key)) {
      clean[key] = value;
    }
  }
  return clean;
}

function buildDraftKey(formKey, userId) {
  const safeUser = userId ? String(userId) : "anon";
  return `${DRAFT_PREFIX}${safeUser}.${formKey}`;
}

export function saveSessionDraft(formKey, userId, data, nowMs = Date.now()) {
  if (typeof window === "undefined" || !formKey) return false;
  const clean = sanitizeDraftPayload(data);
  const envelope = {
    userId: userId || "anon",
    savedAt: nowMs,
    expiresAt: nowMs + DRAFT_TTL_MS,
    data: clean,
  };
  sessionStorage.setItem(buildDraftKey(formKey, userId), JSON.stringify(envelope));
  return true;
}

export function loadSessionDraft(formKey, userId, nowMs = Date.now()) {
  if (typeof window === "undefined" || !formKey) return null;
  const key = buildDraftKey(formKey, userId);
  const raw = sessionStorage.getItem(key);
  if (!raw) return null;
  try {
    const envelope = JSON.parse(raw);
    if (!envelope || envelope.userId !== (userId || "anon") || nowMs > envelope.expiresAt) {
      sessionStorage.removeItem(key);
      return null;
    }
    return envelope.data || null;
  } catch {
    sessionStorage.removeItem(key);
    return null;
  }
}

export function clearSessionDraft(formKey, userId) {
  if (typeof window === "undefined" || !formKey) return;
  sessionStorage.removeItem(buildDraftKey(formKey, userId));
}

export function clearAllSessionDrafts() {
  if (typeof window === "undefined") return;
  const toRemove = [];
  for (let i = 0; i < sessionStorage.length; i += 1) {
    const key = sessionStorage.key(i);
    if (key && key.startsWith(DRAFT_PREFIX)) {
      toRemove.push(key);
    }
  }
  toRemove.forEach((k) => sessionStorage.removeItem(k));
}
