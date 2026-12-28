"use client";

import Link from "next/link";
import { useLocale } from "@/i18n/LocaleContext";
import { MobileContainer, MobileActionButton } from "@/app/components/mobile/MobilePrimitives";
import { FaExclamationTriangle, FaSync } from "react-icons/fa";

export default function OfflineFallbackPage() {
  const { t } = useLocale();

  return (
    <main className="min-h-screen flex items-center justify-center p-4" style={{ background: "var(--bg)", color: "var(--text)" }}>
      <MobileContainer>
        <div
          className="card max-w-md mx-auto text-center space-y-4 p-6"
          role="region"
          aria-labelledby="offline-heading"
        >
          <div
            className="w-14 h-14 mx-auto rounded-full flex items-center justify-center text-2xl"
            style={{ background: "rgba(245, 158, 11, 0.14)", color: "#f59e0b" }}
          >
            <FaExclamationTriangle aria-hidden="true" />
          </div>
          <h1 id="offline-heading" className="text-xl font-bold">
            {t("offline.offlineTitle")}
          </h1>
          <p className="text-sm leading-relaxed" style={{ color: "var(--text-secondary)" }}>
            {t("offline.offlineDescription")}
          </p>
          <div className="flex flex-wrap justify-center gap-3 pt-2">
            <MobileActionButton onClick={() => window.location.reload()}>
              <FaSync aria-hidden="true" /> {t("common.retry")}
            </MobileActionButton>
            <Link href="/patient/dashboard" className="btn btn-secondary mobile-touch-target">
              {t("nav.home")}
            </Link>
          </div>
        </div>
      </MobileContainer>
    </main>
  );
}
