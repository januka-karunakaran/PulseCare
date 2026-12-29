"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import {
  FaHome,
  FaUserMd,
  FaUsers,
  FaCalendarCheck,
  FaPrescriptionBottleAlt,
  FaSignOutAlt,
  FaBed,
  FaFileAlt,
  FaMoneyBillWave,
  FaUserPlus,
  FaUserCog,
  FaCalendarAlt,
  FaHeartbeat,
  FaFlask,
  FaVial,
  FaClipboardList,
} from "react-icons/fa";
import { clearSession, getRefreshToken, getRole } from "@/utils/auth";
import { logoutUser } from "@/services/authService";
import BrandLogo from "./BrandLogo";

const adminLinks = [
  { section: "Overview" },
  { href: "/admin/dashboard", label: "Dashboard", icon: <FaHome /> },
  { href: "/admin/analytics", label: "Analytics & KPI", icon: <FaHeartbeat /> },
  { href: "/admin/reports", label: "Reports", icon: <FaFileAlt /> },
  { section: "People" },
  { href: "/admin/doctors", label: "Doctors", icon: <FaUserMd /> },
  { href: "/admin/patients", label: "Patients", icon: <FaUsers /> },
  { href: "/admin/create-doctor", label: "Add Doctor", icon: <FaUserPlus /> },
  { href: "/admin/create-patient", label: "Add Patient", icon: <FaUserPlus /> },
  { section: "Operations" },
  { href: "/admin/appointments", label: "Appointments", icon: <FaCalendarCheck /> },
  { href: "/admin/prescriptions", label: "Prescriptions", icon: <FaPrescriptionBottleAlt /> },
  { href: "/admin/beds", label: "Bed Management", icon: <FaBed /> },
  { href: "/admin/billing", label: "Billing", icon: <FaMoneyBillWave /> },
  { href: "/admin/lab-tests", label: "Lab Catalog", icon: <FaFlask /> },
  { href: "/pharmacy/dashboard", label: "Pharmacy Ops", icon: <FaPrescriptionBottleAlt /> },
  { href: "/supply-chain", label: "Supply Chain & Stores", icon: <FaClipboardList /> },
  { href: "/interoperability", label: "Interoperability", icon: <FaClipboardList /> },
  { section: "Account" },
  { href: "/profile", label: "Profile", icon: <FaUserCog /> },
];

const doctorLinks = [
  { section: "Overview" },
  { href: "/doctor/dashboard", label: "Dashboard", icon: <FaHome /> },
  { section: "Work" },
  { href: "/doctor/appointments", label: "Appointments", icon: <FaCalendarCheck /> },
  { href: "/doctor/prescriptions", label: "Prescriptions", icon: <FaPrescriptionBottleAlt /> },
  { href: "/doctor/availability", label: "Availability", icon: <FaCalendarAlt /> },
  { href: "/lab/orders", label: "Lab Orders", icon: <FaFlask /> },
  { section: "Account" },
  { href: "/profile", label: "Profile", icon: <FaUserCog /> },
];

const labLinks = [
  { section: "Overview" },
  { href: "/lab/dashboard", label: "Dashboard", icon: <FaHome /> },
  { section: "Laboratory" },
  { href: "/lab/orders", label: "Work Queue", icon: <FaFlask /> },
  { href: "/lab/catalogue", label: "Test Catalogue", icon: <FaFileAlt /> },
  { href: "/lab/specimens", label: "Specimens & Barcodes", icon: <FaVial /> },
  { href: "/lab/processing", label: "Processing & Results", icon: <FaClipboardList /> },
  { href: "/lab/critical-qc", label: "Critical & QC", icon: <FaHeartbeat /> },
  { section: "Account" },
  { href: "/profile", label: "Profile", icon: <FaUserCog /> },
];

const pharmacistLinks = [
  { section: "Overview" },
  { href: "/pharmacy/dashboard", label: "Dashboard", icon: <FaHome /> },
  { section: "Pharmacy Operations" },
  { href: "/pharmacy/prescriptions", label: "Prescription Queue", icon: <FaPrescriptionBottleAlt /> },
  { href: "/pharmacy/inventory", label: "Medicine Catalog", icon: <FaFileAlt /> },
  { href: "/pharmacy/batches", label: "Batches & Stock", icon: <FaBed /> },
  { href: "/supply-chain", label: "Supply Chain & Stores", icon: <FaClipboardList /> },
  { section: "Account" },
  { href: "/profile", label: "Profile", icon: <FaUserCog /> },
];

const billingStaffLinks = [
  { section: "Overview" },
  { href: "/billing/dashboard", label: "Dashboard", icon: <FaHome /> },
  { section: "Billing & Invoicing" },
  { href: "/admin/billing", label: "Invoices & Payments", icon: <FaMoneyBillWave /> },
  { href: "/billing/services", label: "Service Catalog", icon: <FaFileAlt /> },
  { href: "/billing/reconciliation", label: "Reconciliation", icon: <FaCalendarAlt /> },
  { section: "Account" },
  { href: "/profile", label: "Profile", icon: <FaUserCog /> },
];

const patientLinks = [
  { section: "Overview" },
  { href: "/patient/dashboard", label: "Dashboard", icon: <FaHeartbeat /> },
  { section: "Health" },
  { href: "/patient/appointments", label: "Book Appointment", icon: <FaCalendarCheck /> },
  { href: "/patient/my-appointments", label: "My Appointments", icon: <FaCalendarAlt /> },
  { href: "/portal/records", label: "Medical Records", icon: <FaFileAlt /> },
  { href: "/patient/my-prescriptions", label: "My Prescriptions", icon: <FaPrescriptionBottleAlt /> },
  { href: "/patient/reminders", label: "Reminders", icon: <FaCalendarCheck /> },
  { href: "/patient/billing", label: "My Bills & Payments", icon: <FaMoneyBillWave /> },
  { section: "Account" },
  { href: "/profile", label: "Profile", icon: <FaUserCog /> },
];

export default function Sidebar() {
  const pathname = usePathname();
  const role = getRole();

  let links = [];
  if (role === "ADMIN") links = adminLinks;
  else if (role === "DOCTOR") links = doctorLinks;
  else if (role === "LAB_TECH") links = labLinks;
  else if (role === "PHARMACIST") links = pharmacistLinks;
  else if (role === "BILLING_STAFF") links = billingStaffLinks;
  else if (role === "PATIENT") links = patientLinks;

  const handleLogout = async () => {
    try {
      const refreshToken = getRefreshToken();
      if (refreshToken) {
        await logoutUser(refreshToken);
      }
    } catch (error) {
      console.error(error);
    } finally {
      clearSession();
      window.location.href = "/login";
    }
  };

  const brandLabel =
    role === "ADMIN"
      ? "Admin Panel"
      : role === "DOCTOR"
      ? "Doctor Portal"
      : role === "LAB_TECH"
      ? "Laboratory Portal"
      : role === "PHARMACIST"
      ? "Pharmacy Portal"
      : role === "BILLING_STAFF"
      ? "Billing Portal"
      : "Patient Portal";

  return (
    <aside className="sidebar">
      {/* Brand */}
      <div className="sidebar-brand">
        <div className="sidebar-brand-icon">
          <BrandLogo size={34} />
        </div>
        <div>
          <div className="sidebar-brand-name flex items-center gap-1">
            <span>PulseCare</span>
            <span style={{ color: "var(--primary)" }}>Clinic</span>
          </div>
          <div style={{ fontSize: 11, color: "var(--text-muted)", fontWeight: 600 }}>{brandLabel}</div>
        </div>
      </div>

      {/* Nav */}
      <nav style={{ flex: 1 }}>
        {links.map((link, i) => {
          if (link.section) {
            return (
              <div key={`section-${i}`} className="sidebar-section-label">
                {link.section}
              </div>
            );
          }
          const isActive = pathname === link.href || pathname.startsWith(link.href + "/");
          return (
            <Link
              key={link.href}
              href={link.href}
              className={`sidebar-link${isActive ? " active" : ""}`}
            >
              <span className="sidebar-link-icon">{link.icon}</span>
              <span>{link.label}</span>
            </Link>
          );
        })}
      </nav>

      {/* Logout */}
      <div className="sidebar-logout">
        <button
          onClick={handleLogout}
          className="sidebar-link"
          style={{ width: "100%", background: "none", border: "none", cursor: "pointer", color: "var(--rose)" }}
        >
          <span className="sidebar-link-icon"><FaSignOutAlt /></span>
          <span>Logout</span>
        </button>
      </div>
    </aside>
  );
}
