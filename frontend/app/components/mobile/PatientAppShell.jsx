"use client";

import { useState } from "react";
import Link from "next/link";
import Sidebar from "../Sidebar";
import Topbar from "../Topbar";
import { MobileContainer } from "./MobilePrimitives";
import PatientMobileNav from "./PatientMobileNav";
import LanguageSwitcher from "./LanguageSwitcher";
import ConnectionStatusBanner from "./ConnectionStatusBanner";
import NotificationCenter from "../NotificationCenter";
import { useLocale } from "@/i18n/LocaleContext";
import { clearSession, getRefreshToken, getUser } from "@/utils/auth";
import { logoutUser } from "@/services/authService";
import { FaBars, FaTimes, FaSignOutAlt, FaUserCog } from "react-icons/fa";

export default function PatientAppShell({ title, subtitle, children, navSlot }) {
  const [drawerOpen, setDrawerOpen] = useState(false);
  const { t } = useLocale();
  const user = getUser();

  const handleLogout = async () => {
    try {
      const rt = getRefreshToken();
      if (rt) await logoutUser(rt);
    } catch {
      // ignore logout error and clear local session
    } finally {
      clearSession();
      window.location.href = "/login";
    }
  };

  return (
    <div className="app-container">
      <a
        href="#patient-main-content"
        className="sr-only focus:not-sr-only focus:fixed focus:top-2 focus:left-2 focus:z-50 focus:px-3 focus:py-2 focus:rounded bg-blue-600 text-white text-xs font-semibold"
      >
        Skip to main content
      </a>

      {/* Desktop Sidebar */}
      <div className="hidden md:block">
        <Sidebar />
      </div>

      {/* Mobile Drawer Overlay */}
      {drawerOpen && (
        <div
          className="fixed inset-0 z-50 md:hidden flex"
          role="dialog"
          aria-modal="true"
          aria-label="Patient navigation menu"
          onKeyDown={(e) => {
            if (e.key === "Escape") setDrawerOpen(false);
          }}
        >
          <div
            className="fixed inset-0 bg-slate-900/50"
            onClick={() => setDrawerOpen(false)}
          />
          <aside className="relative z-10 w-72 max-w-[85vw] bg-white dark:bg-slate-900 h-full shadow-xl flex flex-col justify-between p-4 overflow-y-auto">
            <div>
              <div className="flex items-center justify-between pb-4 border-b border-slate-200 dark:border-slate-700">
                <span className="font-bold text-base text-blue-700 dark:text-sky-400">PulseCare Patient</span>
                <button
                  type="button"
                  onClick={() => setDrawerOpen(false)}
                  aria-label="Close navigation menu"
                  className="mobile-touch-target inline-flex items-center justify-center rounded-lg p-2 text-slate-600 dark:text-slate-300"
                >
                  <FaTimes />
                </button>
              </div>
              {navSlot ? (
                <div className="mt-4" onClick={() => setDrawerOpen(false)}>{navSlot}</div>
              ) : (
                <nav aria-label="Mobile patient links" className="mt-4 space-y-1">
                  <Link href="/patient/dashboard" className="block px-3 py-2.5 rounded-lg text-sm font-medium hover:bg-slate-100 dark:hover:bg-slate-800" onClick={() => setDrawerOpen(false)}>{t("nav.home")}</Link>
                  <Link href="/patient/my-appointments" className="block px-3 py-2.5 rounded-lg text-sm font-medium hover:bg-slate-100 dark:hover:bg-slate-800" onClick={() => setDrawerOpen(false)}>{t("nav.appointments")}</Link>
                  <Link href="/portal/records" className="block px-3 py-2.5 rounded-lg text-sm font-medium hover:bg-slate-100 dark:hover:bg-slate-800" onClick={() => setDrawerOpen(false)}>{t("nav.records")}</Link>
                  <Link href="/patient/my-prescriptions" className="block px-3 py-2.5 rounded-lg text-sm font-medium hover:bg-slate-100 dark:hover:bg-slate-800" onClick={() => setDrawerOpen(false)}>{t("nav.medications")}</Link>
                  <Link href="/profile" className="block px-3 py-2.5 rounded-lg text-sm font-medium hover:bg-slate-100 dark:hover:bg-slate-800" onClick={() => setDrawerOpen(false)}>{t("nav.profile")}</Link>
                </nav>
              )}
            </div>
            <div className="pt-4 border-t border-slate-200 dark:border-slate-700 space-y-2">
              <div className="text-xs text-slate-500 px-2 truncate">{user?.fullName || user?.email || "Patient"}</div>
              <button
                type="button"
                onClick={handleLogout}
                className="w-full mobile-touch-target flex items-center gap-2 px-3 py-2 rounded-lg text-sm font-semibold text-red-600 hover:bg-red-50 dark:hover:bg-red-950/30"
              >
                <FaSignOutAlt /> Sign Out
              </button>
            </div>
          </aside>
        </div>
      )}

      <div className="main-content flex-1 min-w-0">
        {/* Mobile Header */}
        <header className="md:hidden flex items-center justify-between px-3 py-2.5 bg-white dark:bg-slate-900 border-b border-slate-200 dark:border-slate-800 sticky top-0 z-30">
          <button
            type="button"
            onClick={() => setDrawerOpen(true)}
            aria-label="Open navigation menu"
            aria-expanded={drawerOpen}
            className="mobile-touch-target inline-flex items-center justify-center rounded-lg p-2 text-slate-700 dark:text-slate-200"
          >
            <FaBars />
          </button>
          <div className="text-center min-w-0 px-2">
            <div className="font-bold text-sm truncate">{title || "PulseCare"}</div>
            {subtitle && <div className="text-[11px] text-slate-500 truncate">{subtitle}</div>}
          </div>
          <div className="flex items-center gap-1">
            <NotificationCenter />
            <LanguageSwitcher compact />
            <Link
              href="/profile"
              aria-label="Patient profile and preferences"
              className="mobile-touch-target inline-flex items-center justify-center rounded-lg p-2 text-slate-700 dark:text-slate-200"
            >
              <FaUserCog />
            </Link>
          </div>
        </header>

        {/* Desktop Header */}
        <div className="hidden md:flex md:items-center md:justify-between">
          <div className="flex-1 min-w-0">
            <Topbar title={title} subtitle={subtitle} />
          </div>
          <div className="pr-4">
            <LanguageSwitcher />
          </div>
        </div>

        <ConnectionStatusBanner />

        <main id="patient-main-content" className="content-area">
          <MobileContainer>{children}</MobileContainer>
        </main>
        <PatientMobileNav />
      </div>
    </div>
  );
}
