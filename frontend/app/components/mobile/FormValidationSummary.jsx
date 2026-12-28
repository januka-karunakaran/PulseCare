"use client";

import { useLocale } from "@/i18n/LocaleContext";
import { FaExclamationCircle } from "react-icons/fa";

export default function FormValidationSummary({ errors = [] }) {
  const { t } = useLocale();
  if (!Array.isArray(errors) || errors.length === 0) return null;

  return (
    <div
      role="alert"
      aria-live="assertive"
      className="rounded-xl border border-red-300 bg-red-50 dark:bg-red-950/30 dark:border-red-800 p-4 mb-4 text-sm text-red-900 dark:text-red-200"
    >
      <div className="flex items-center gap-2 font-bold mb-2">
        <FaExclamationCircle aria-hidden="true" />
        <span>{t("validation.summaryTitle")}</span>
      </div>
      <ul className="list-disc pl-5 space-y-1">
        {errors.map((err, idx) => (
          <li key={err.fieldId || idx}>
            {err.fieldId ? (
              <a href={`#${err.fieldId}`} className="underline font-medium">
                {err.message}
              </a>
            ) : (
              <span>{err.message}</span>
            )}
          </li>
        ))}
      </ul>
    </div>
  );
}
