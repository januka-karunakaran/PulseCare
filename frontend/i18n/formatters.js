import { LOCALE_META, normalizeLocale } from "./index.js";

function resolveIntlLocale(locale) {
  const code = normalizeLocale(locale);
  return LOCALE_META[code]?.intlLocale || "en-LK";
}

function toValidDate(value) {
  if (!value) return null;
  const d = value instanceof Date ? value : new Date(value);
  return Number.isNaN(d.getTime()) ? null : d;
}

export function formatLocalizedDate(value, locale = "en", options = {}) {
  const date = toValidDate(value);
  if (!date) return "—";
  return new Intl.DateTimeFormat(resolveIntlLocale(locale), {
    year: "numeric",
    month: "short",
    day: "2-digit",
    ...options,
  }).format(date);
}

export function formatLocalizedTime(value, locale = "en", options = {}) {
  const date = toValidDate(value);
  if (!date) return "—";
  return new Intl.DateTimeFormat(resolveIntlLocale(locale), {
    hour: "2-digit",
    minute: "2-digit",
    ...options,
  }).format(date);
}

export function formatLocalizedDateTime(value, locale = "en", options = {}) {
  const date = toValidDate(value);
  if (!date) return "—";
  return new Intl.DateTimeFormat(resolveIntlLocale(locale), {
    year: "numeric",
    month: "short",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
    ...options,
  }).format(date);
}

export function formatLocalizedNumber(value, locale = "en", options = {}) {
  if (value === null || value === undefined || Number.isNaN(Number(value))) {
    return "—";
  }
  return new Intl.NumberFormat(resolveIntlLocale(locale), options).format(Number(value));
}

export function formatLocalizedCurrencyLkr(value, locale = "en") {
  if (value === null || value === undefined || Number.isNaN(Number(value))) {
    return "LKR —";
  }
  return new Intl.NumberFormat(resolveIntlLocale(locale), {
    style: "currency",
    currency: "LKR",
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  }).format(Number(value));
}

/**
 * Formats a numeric clinical measurement paired with an explicit non-translated clinical unit
 * (e.g., "mg/dL", "mmHg", "bpm") so unit symbols are never altered across locales.
 */
export function formatClinicalMeasurement(value, unit, locale = "en") {
  if (value === null || value === undefined || Number.isNaN(Number(value))) {
    return "—";
  }
  const formatted = formatLocalizedNumber(value, locale);
  return unit ? `${formatted} ${unit}` : formatted;
}
