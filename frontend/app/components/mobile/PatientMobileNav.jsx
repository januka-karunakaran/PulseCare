"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { getRole } from "@/utils/auth";
import { useLocale } from "@/i18n/LocaleContext";
import { FaHeartbeat, FaCalendarAlt, FaFileMedical, FaPrescriptionBottleAlt, FaUserCog } from "react-icons/fa";

const NAV_ITEMS = [
  { href: "/patient/dashboard", key: "nav.home", icon: <FaHeartbeat /> },
  { href: "/patient/my-appointments", key: "nav.appointments", icon: <FaCalendarAlt /> },
  { href: "/portal/records", key: "nav.records", icon: <FaFileMedical /> },
  { href: "/patient/my-prescriptions", key: "nav.medications", icon: <FaPrescriptionBottleAlt /> },
  { href: "/profile", key: "nav.profile", icon: <FaUserCog /> },
];

export default function PatientMobileNav() {
  const pathname = usePathname();
  const { t } = useLocale();
  const role = getRole();

  if (role && role !== "PATIENT") {
    return null;
  }

  return (
    <nav
      aria-label="Patient mobile bottom navigation"
      className="md:hidden fixed bottom-0 left-0 right-0 z-40 bg-white/95 dark:bg-slate-900/95 backdrop-blur border-t border-slate-200 dark:border-slate-800 px-1 pb-[env(safe-area-inset-bottom,0px)]"
    >
      <ul className="grid grid-cols-5">
        {NAV_ITEMS.map((item) => {
          const active = pathname === item.href || pathname?.startsWith(item.href + "/");
          return (
            <li key={item.href}>
              <Link
                href={item.href}
                aria-current={active ? "page" : undefined}
                className={`mobile-touch-target flex flex-col items-center justify-center py-1.5 text-[11px] font-semibold transition ${
                  active
                    ? "text-blue-600 dark:text-sky-400"
                    : "text-slate-500 dark:text-slate-400 hover:text-slate-800"
                }`}
              >
                <span className="text-base mb-0.5" aria-hidden="true">{item.icon}</span>
                <span className="truncate max-w-full px-1">{t(item.key)}</span>
              </Link>
            </li>
          );
        })}
      </ul>
    </nav>
  );
}
