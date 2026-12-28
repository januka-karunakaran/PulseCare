"use client";

import { createContext, useCallback, useContext, useEffect, useMemo, useState } from "react";
import {
  DEFAULT_LOCALE,
  LOCALE_META,
  LOCALE_STORAGE_KEY,
  SUPPORTED_LOCALES,
  normalizeLocale,
  translate,
} from "./index";

const LocaleContext = createContext({
  locale: DEFAULT_LOCALE,
  localeMeta: LOCALE_META[DEFAULT_LOCALE],
  supportedLocales: SUPPORTED_LOCALES,
  setLocale: () => {},
  t: (key) => key,
});

export function LocaleProvider({ children }) {
  const [locale, setLocaleState] = useState(() => {
    if (typeof window === "undefined") return DEFAULT_LOCALE;
    return normalizeLocale(localStorage.getItem(LOCALE_STORAGE_KEY));
  });

  useEffect(() => {
    if (typeof document !== "undefined") {
      document.documentElement.lang = locale;
    }
  }, [locale]);

  const setLocale = useCallback((nextLocale) => {
    const normalized = normalizeLocale(nextLocale);
    setLocaleState(normalized);
    if (typeof window !== "undefined") {
      localStorage.setItem(LOCALE_STORAGE_KEY, normalized);
      if (typeof document !== "undefined") {
        document.documentElement.lang = normalized;
      }
    }
  }, []);

  const t = useCallback(
    (key, params) => translate(locale, key, params),
    [locale]
  );

  const value = useMemo(
    () => ({
      locale,
      localeMeta: LOCALE_META[locale] || LOCALE_META[DEFAULT_LOCALE],
      supportedLocales: SUPPORTED_LOCALES,
      setLocale,
      t,
    }),
    [locale, setLocale, t]
  );

  return <LocaleContext.Provider value={value}>{children}</LocaleContext.Provider>;
}

export function useLocale() {
  return useContext(LocaleContext);
}
