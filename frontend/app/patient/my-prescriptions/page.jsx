"use client";

import { useEffect, useState, useMemo } from "react";
import ProtectedRoute from "@/app/components/ProtectedRoute";
import PatientAppShell from "@/app/components/mobile/PatientAppShell";
import {
  MobileContainer,
  MobileSkeleton,
  MobileEmptyState,
} from "@/app/components/mobile/MobilePrimitives";
import { getUser } from "@/utils/auth";
import { getPrescriptionsByPatient, downloadPrescriptionPdf } from "@/services/prescriptionService";
import { getAllDoctors } from "@/services/appointmentService";
import { FaPrescription, FaPrint, FaDownload } from "react-icons/fa";

export default function PatientMyPrescriptionsPage() {
  const [prescriptions, setPrescriptions] = useState([]);
  const [doctors, setDoctors] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);
  const [scopeFilter, setScopeFilter] = useState("ALL");
  const [referenceTime] = useState(() => Date.now());

  const user = typeof window !== "undefined" ? getUser() : null;

  useEffect(() => {
    if (!user?.userId) return;

    let cancelled = false;
    const loadData = async () => {
      try {
        setLoading(true);
        const [prescriptionData, doctorData] = await Promise.all([
          getPrescriptionsByPatient(user.userId),
          getAllDoctors(),
        ]);

        if (!cancelled) {
          setPrescriptions(prescriptionData);
          setDoctors(doctorData);
        }
      } catch (err) {
        if (!cancelled) setError(err.message || "Failed to load prescriptions");
      } finally {
        if (!cancelled) setLoading(false);
      }
    };

    const timerId = window.setTimeout(loadData, 0);
    return () => {
      cancelled = true;
      window.clearTimeout(timerId);
    };
  }, [user?.userId]);

  const doctorMap = useMemo(() => {
    const map = {};
    doctors.forEach((doctor) => {
      map[doctor.id] = doctor;
    });
    return map;
  }, [doctors]);

  const handlePrint = (prescriptionId) => {
    const printContent = document.getElementById(
      `print-prescription-${prescriptionId}`,
    );
    if (!printContent) return;

    const printWindow = window.open("", "_blank");
    printWindow.document.write(`
      <html>
        <head>
          <title>Prescription</title>
          <style>
            body {
              font-family: Arial, sans-serif;
              padding: 30px;
              color: #111827;
            }
            h1 {
              margin-bottom: 20px;
            }
            .card {
              border: 1px solid #d1d5db;
              border-radius: 12px;
              padding: 20px;
            }
            ul {
              padding-left: 20px;
            }
            p {
              margin: 8px 0;
            }
          </style>
        </head>
        <body>
          ${printContent.innerHTML}
        </body>
      </html>
    `);
    printWindow.document.close();
    printWindow.print();
  };

  const isCurrentPrescription = (item) => {
    if (item.status && String(item.status).toUpperCase() === "COMPLETED") return false;
    if (!item.createdAt) return true;
    const ageMs = referenceTime - new Date(item.createdAt).getTime();
    return ageMs <= 30 * 24 * 60 * 60 * 1000;
  };

  const filteredPrescriptions = useMemo(() => {
    return prescriptions.filter((item) => {
      if (scopeFilter === "CURRENT") return isCurrentPrescription(item);
      if (scopeFilter === "HISTORICAL") return !isCurrentPrescription(item);
      return true;
    });
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [prescriptions, scopeFilter, referenceTime]);

  if (loading) {
    return (
      <ProtectedRoute allowedRoles={["PATIENT"]}>
        <PatientAppShell
          title="My Prescriptions"
          subtitle="Access your electronic prescriptions, pharmacy orders, and dosage logs"
        >
          <MobileContainer>
            <MobileSkeleton lines={4} />
          </MobileContainer>
        </PatientAppShell>
      </ProtectedRoute>
    );
  }

  return (
    <ProtectedRoute allowedRoles={["PATIENT"]}>
      <PatientAppShell
        title="My Prescriptions"
        subtitle="Access your electronic prescriptions, pharmacy orders, and dosage logs"
      >
        <MobileContainer>
          {error && (
            <div role="alert" className="badge-red" style={{ display: "flex", alignItems: "center", gap: "8px", padding: "10px 14px", borderRadius: "8px", fontSize: "13px", marginBottom: "16px", textTransform: "none" }}>
              <span>{error}</span>
            </div>
          )}

          {/* Current vs Historical Filter */}
          <div className="flex flex-wrap gap-2 mb-4" role="tablist" aria-label="Filter prescriptions by timeframe">
            {[
              { id: "ALL", label: `All (${prescriptions.length})` },
              { id: "CURRENT", label: "Current (Last 30 Days)" },
              { id: "HISTORICAL", label: "Historical" },
            ].map((tab) => (
              <button
                key={tab.id}
                type="button"
                role="tab"
                aria-selected={scopeFilter === tab.id}
                onClick={() => setScopeFilter(tab.id)}
                className={`btn btn-sm mobile-touch-target ${scopeFilter === tab.id ? "btn-primary" : "btn-secondary"}`}
              >
                {tab.label}
              </button>
            ))}
          </div>

          {filteredPrescriptions.length === 0 && !error ? (
            <MobileEmptyState
              icon={<FaPrescription aria-hidden="true" />}
              title="No prescriptions found"
              description={
                prescriptions.length === 0
                  ? "No prescriptions found in your account."
                  : "Try switching between Current and Historical tabs."
              }
            />
          ) : (
            <div className="grid-2">
              {filteredPrescriptions.map((item) => {
                const doctor = doctorMap[item.doctorId];
                const current = isCurrentPrescription(item);

                return (
                  <div key={item.id} className="card fade-in" style={{ display: "flex", flexDirection: "column", gap: "16px", borderLeft: `4px solid ${current ? "var(--emerald)" : "var(--border)"}` }}>
                    <div id={`print-prescription-${item.id}`} style={{ display: "flex", flexDirection: "column", gap: "14px" }}>
                      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", borderBottom: "1px solid var(--border)", paddingBottom: "10px", gap: "8px" }}>
                        <div style={{ display: "flex", alignItems: "center", gap: "10px" }}>
                          <div style={{ width: "34px", height: "34px", borderRadius: "8px", background: "rgba(16,185,129,0.1)", color: "var(--emerald)", display: "flex", alignItems: "center", justifyContent: "center" }}>
                            <FaPrescription aria-hidden="true" />
                          </div>
                          <h3 style={{ fontSize: "16px", fontWeight: "700", color: "var(--text)" }}>Prescription Form</h3>
                        </div>
                        <span className={`badge ${current ? "badge-green" : "badge-gray"}`} style={{ fontSize: "10px" }}>
                          {current ? "Current Rx" : "Historical Rx"}
                        </span>
                      </div>

                      <div className="grid grid-cols-1 sm:grid-cols-2 gap-3" style={{ fontSize: "13px" }}>
                        <div>
                          <span style={{ display: "block", fontSize: "10px", textTransform: "uppercase", color: "var(--text-muted)", fontWeight: "700" }}>Attending Doctor</span>
                          <span style={{ color: "var(--text)", fontWeight: "600" }}>Dr. {doctor?.fullName || "Practitioner"}</span>
                        </div>
                        <div>
                          <span style={{ display: "block", fontSize: "10px", textTransform: "uppercase", color: "var(--text-muted)", fontWeight: "700" }}>Specialization</span>
                          <span style={{ color: "var(--text-secondary)" }}>{doctor?.specialization || "-"}</span>
                        </div>
                        <div>
                          <span style={{ display: "block", fontSize: "10px", textTransform: "uppercase", color: "var(--text-muted)", fontWeight: "700" }}>Appointment ID</span>
                          <span style={{ color: "var(--text-secondary)" }}>{item.appointmentId}</span>
                        </div>
                        <div>
                          <span style={{ display: "block", fontSize: "10px", textTransform: "uppercase", color: "var(--text-muted)", fontWeight: "700" }}>Prescribed Date</span>
                          <span style={{ color: "var(--text-secondary)" }}>{item.createdAt ? new Date(item.createdAt).toLocaleDateString() : "—"}</span>
                        </div>
                      </div>

                      <div style={{ background: "var(--surface-2)", borderRadius: "10px", padding: "12px", border: "1px solid var(--border)" }}>
                        <span style={{ display: "block", fontSize: "10px", textTransform: "uppercase", color: "var(--text-muted)", fontWeight: "700", marginBottom: "6px" }}>Medicines &amp; Dosage</span>
                        <ul style={{ paddingLeft: "16px", color: "var(--text-primary)", fontSize: "13px", display: "flex", flexDirection: "column", gap: "4px" }}>
                          {item.medicines?.map((medicine, index) => (
                            <li key={index}>{medicine}</li>
                          ))}
                        </ul>
                      </div>

                      {item.dosageInstructions && (
                        <div>
                          <span style={{ display: "block", fontSize: "10px", textTransform: "uppercase", color: "var(--text-muted)", fontWeight: "700", marginBottom: "2px" }}>Instructions</span>
                          <p style={{ fontSize: "12.5px", color: "var(--text-secondary)" }}>{item.dosageInstructions}</p>
                        </div>
                      )}

                      {item.notes && (
                        <div style={{ borderTop: "1px solid var(--border)", paddingTop: "10px" }}>
                          <span style={{ display: "block", fontSize: "10px", textTransform: "uppercase", color: "var(--text-muted)", fontWeight: "700", marginBottom: "2px" }}>Notes / Reminders</span>
                          <p style={{ fontSize: "12.5px", color: "var(--text-secondary)", fontStyle: "italic" }}>&quot;{item.notes}&quot;</p>
                        </div>
                      )}
                    </div>

                    <div style={{ display: "flex", gap: "10px", borderTop: "1px solid var(--border)", paddingTop: "14px", marginTop: "auto" }}>
                      <button
                        type="button"
                        onClick={() => handlePrint(item.id)}
                        className="btn btn-secondary btn-sm mobile-touch-target"
                        style={{ flex: 1, justifyContent: "center" }}
                      >
                        <FaPrint aria-hidden="true" /> Print
                      </button>
                      <button
                        type="button"
                        onClick={async () => {
                          try {
                            await downloadPrescriptionPdf(item.id);
                          } catch (err) {
                            setError(err.message || "Failed to download PDF");
                          }
                        }}
                        className="btn btn-primary btn-sm mobile-touch-target"
                        style={{ flex: 1, justifyContent: "center" }}
                      >
                        <FaDownload aria-hidden="true" /> Download PDF
                      </button>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </MobileContainer>
      </PatientAppShell>
    </ProtectedRoute>
  );
}
