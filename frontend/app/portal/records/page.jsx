"use client";

import { useState } from "react";
import PatientAppShell from "@/app/components/mobile/PatientAppShell";
import {
  MobileContainer,
  MobileCard,
  MobileEmptyState,
} from "@/app/components/mobile/MobilePrimitives";
import { FaFileMedical, FaFlask, FaXRay, FaFileInvoiceDollar, FaShieldAlt } from "react-icons/fa";

const RECORD_CATEGORIES = [
  { id: "ALL", label: "All Records", icon: FaFileMedical },
  { id: "CLINICAL", label: "Clinical Notes", icon: FaFileMedical },
  { id: "LAB", label: "Lab Results", icon: FaFlask },
  { id: "RADIOLOGY", label: "Radiology", icon: FaXRay },
  { id: "BILLING", label: "Billing (LKR)", icon: FaFileInvoiceDollar },
];

export default function PortalRecordsResultsBillingPage() {
  const [category, setCategory] = useState("ALL");

  return (
    <PatientAppShell
      title="Released Records, Results & Billing"
      subtitle="Only clinician-signed, formally released records and authoritative LKR invoice summaries are shown."
    >
      <MobileContainer>
        {/* Clinical & Integration Governance Notice */}
        <MobileCard
          title="Portal Clinical & Integration Boundaries"
          subtitle="Live authenticated API only — clinical records are never cached offline."
          className="mb-4"
        >
          <div className="space-y-2 text-sm" style={{ color: "var(--text-secondary)" }}>
            <div className="flex items-center gap-2">
              <FaShieldAlt style={{ color: "var(--cyan)", flexShrink: 0 }} aria-hidden="true" />
              <span>
                Radiology Imaging Mode:{" "}
                <span className="font-mono font-semibold" style={{ color: "var(--text)" }}>
                  METADATA_ONLY_NO_PACS
                </span>
              </span>
            </div>
            <div className="flex items-center gap-2">
              <FaFileInvoiceDollar style={{ color: "var(--amber)", flexShrink: 0 }} aria-hidden="true" />
              <span>
                Online Payment Gateway:{" "}
                <span className="font-mono font-semibold" style={{ color: "var(--text)" }}>
                  NOT_CONFIGURED
                </span>
              </span>
            </div>
          </div>
        </MobileCard>

        {/* Accessible Category Filter Pills */}
        <div
          role="tablist"
          aria-label="Filter released medical records by category"
          className="flex flex-wrap gap-2 mb-4"
        >
          {RECORD_CATEGORIES.map((cat) => {
            const Icon = cat.icon;
            const active = category === cat.id;
            return (
              <button
                key={cat.id}
                type="button"
                role="tab"
                aria-selected={active}
                onClick={() => setCategory(cat.id)}
                className={`btn btn-sm mobile-touch-target ${active ? "btn-primary" : "btn-secondary"}`}
              >
                <Icon aria-hidden="true" />
                <span>{cat.label}</span>
              </button>
            );
          })}
        </div>

        {/* Released Records List */}
        <MobileEmptyState
          icon={<FaFileMedical aria-hidden="true" />}
          title={`No released ${category === "ALL" ? "records" : category.toLowerCase()} loaded`}
          description="Sign in as a verified patient to retrieve clinician-signed summaries, lab reports, radiology metadata, and LKR billing statements from the live server."
        />
      </MobileContainer>
    </PatientAppShell>
  );
}
