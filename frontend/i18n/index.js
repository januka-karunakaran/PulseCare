import enMessages from "./en.json" with { type: "json" };
import taMessages from "./ta.json" with { type: "json" };
import siMessages from "./si.json" with { type: "json" };

export const SUPPORTED_LOCALES = ["en", "ta", "si"];
export const DEFAULT_LOCALE = "en";
export const LOCALE_STORAGE_KEY = "pulsecare.locale";

export const LOCALE_META = {
  en: { code: "en", label: "English", nativeLabel: "English", intlLocale: "en-LK" },
  ta: { code: "ta", label: "Tamil", nativeLabel: "தமிழ்", intlLocale: "ta-LK" },
  si: { code: "si", label: "Sinhala", nativeLabel: "සිංහල", intlLocale: "si-LK" },
};

const dictionaries = {
  en: enMessages,
  ta: taMessages,
  si: siMessages,
};

const missingKeysLogged = new Set();

export function registerLocaleDictionary(locale, messages) {
  if (!SUPPORTED_LOCALES.includes(locale) || !messages || typeof messages !== "object") {
    return;
  }
  dictionaries[locale] = { ...dictionaries[locale], ...messages };
}

export function normalizeLocale(locale) {
  if (!locale || typeof locale !== "string") return DEFAULT_LOCALE;
  const short = locale.toLowerCase().split("-")[0];
  return SUPPORTED_LOCALES.includes(short) ? short : DEFAULT_LOCALE;
}

export function getNestedValue(obj, path) {
  if (!obj || !path) return undefined;
  return path.split(".").reduce((acc, part) => (acc && acc[part] !== undefined ? acc[part] : undefined), obj);
}

export function interpolateParams(template, params) {
  if (typeof template !== "string" || !params) return template;
  return template.replace(/\{\{\s*([a-zA-Z0-9_]+)\s*\}\}/g, (_, token) =>
    params[token] !== undefined ? String(params[token]) : `{{${token}}}`
  );
}

export function translate(locale, key, params = null, customDictionaries = dictionaries) {
  const safeLocale = normalizeLocale(locale);
  const activeDict = customDictionaries[safeLocale] || {};
  const fallbackDict = customDictionaries[DEFAULT_LOCALE] || {};

  let value = getNestedValue(activeDict, key);
  if (value === undefined) {
    const cacheKey = `${safeLocale}:${key}`;
    if (!missingKeysLogged.has(cacheKey)) {
      missingKeysLogged.add(cacheKey);
      if (typeof process !== "undefined" && process.env.NODE_ENV === "development") {
        console.warn(`[i18n] Missing translation key "${key}" for locale "${safeLocale}". Falling back to "${DEFAULT_LOCALE}".`);
      }
    }
    value = getNestedValue(fallbackDict, key);
  }

  if (value === undefined) {
    return key;
  }
  return interpolateParams(value, params);
}

export function getMissingKeysSnapshot() {
  return Array.from(missingKeysLogged);
}
