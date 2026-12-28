"use client";

import { useLocale } from "@/i18n/LocaleContext";
import { LOCALE_META } from "@/i18n";
import { FaGlobe } from "react-icons/fa";

export default function LanguageSwitcher({ compact = false, className = "" }) {
  const { locale, supportedLocales, setLocale } = useLocale();

  return (
    <div
      className={`inline-flex items-center gap-1.5 rounded-lg border px-2 mobile-touch-target ${className}`}
      style={{
        borderColor: "var(--border)",
        background: "var(--surface-2)",
        color: "var(--text-primary)",
      }}
    >
      <FaGlobe style={{ color: "var(--cyan)", flexShrink: 0 }} aria-hidden="true" />
      <label htmlFor={compact ? "lang-select-compact" : "lang-select"} className="sr-only">
        Language
      </label>
      <select
        id={compact ? "lang-select-compact" : "lang-select"}
        aria-label="Select language"
        value={locale}
        onChange={(e) => setLocale(e.target.value)}
        className="bg-transparent text-xs font-semibold outline-none cursor-pointer py-2"
        style={{ color: "var(--text-primary)" }}
      >
        {supportedLocales.map((code) => {
          const meta = LOCALE_META[code];
          return (
            <option key={code} value={code} style={{ color: "#0f172a", background: "#ffffff" }}>
              {compact ? code.toUpperCase() : `${meta.nativeLabel} (${code.toUpperCase()})`}
            </option>
          );
        })}
      </select>
    </div>
  );
}
