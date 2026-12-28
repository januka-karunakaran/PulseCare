"use client";

import { useCallback, useEffect, useMemo, useState } from "react";
import Link from "next/link";
import ProtectedRoute from "@/app/components/ProtectedRoute";
import PatientAppShell from "@/app/components/mobile/PatientAppShell";
import {
  MobileContainer,
  MobileSkeleton,
  MobileEmptyState,
} from "@/app/components/mobile/MobilePrimitives";
import { getUser } from "@/utils/auth";
import {
  getPatientAppointments,
  getAllDoctors,
} from "@/services/appointmentService";
import { FaCalendarAlt, FaSearch, FaSync, FaPlus } from "react-icons/fa";

const STATUS_BADGE = {
  PENDING: "badge-yellow",
  APPROVED: "badge-blue",
  COMPLETED: "badge-green",
  CANCELLED: "badge-red",
  REJECTED: "badge-red",
};

export default function PatientMyAppointmentsPage() {
  const [appointments, setAppointments] = useState([]);
  const [doctors, setDoctors] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [search, setSearch] = useState("");
  const [statusFilter, setStatusFilter] = useState("ALL");

  const user = typeof window !== "undefined" ? getUser() : null;

  const loadData = useCallback(async () => {
    if (!user?.userId) return;
    try {
      setLoading(true);
      setError("");
      const [appointmentData, doctorData] = await Promise.all([
        getPatientAppointments(user.userId),
        getAllDoctors(),
      ]);
      setAppointments(appointmentData);
      setDoctors(doctorData);
    } catch (err) {
      setError(err.message || "Failed to load appointments");
    } finally {
      setLoading(false);
    }
  }, [user?.userId]);

  useEffect(() => {
    const timerId = window.setTimeout(loadData, 0);
    return () => window.clearTimeout(timerId);
  }, [loadData]);

  const doctorMap = useMemo(() => {
    const map = {};
    doctors.forEach((d) => { map[d.id] = d; });
    return map;
  }, [doctors]);

  const filtered = useMemo(() => {
    return appointments.filter((a) => {
      const doctor = doctorMap[a.doctorId];
      const q = search.toLowerCase();
      const matchSearch =
        !q ||
        doctor?.fullName?.toLowerCase().includes(q) ||
        doctor?.specialization?.toLowerCase().includes(q) ||
        a.reason?.toLowerCase().includes(q) ||
        a.appointmentDate?.includes(q);
      const matchStatus = statusFilter === "ALL" || a.status === statusFilter;
      return matchSearch && matchStatus;
    });
  }, [appointments, search, statusFilter, doctorMap]);

  return (
    <ProtectedRoute allowedRoles={["PATIENT"]}>
      <PatientAppShell
        title="My Appointments"
        subtitle="Track and manage your scheduled consultations"
      >
        <MobileContainer>
          {/* Action Bar */}
          <div className="flex flex-wrap items-center justify-between gap-2 mb-4">
            <div className="flex flex-wrap gap-2">
              <button type="button" onClick={loadData} className="btn btn-secondary btn-sm mobile-touch-target">
                <FaSync aria-hidden="true" /> Refresh
              </button>
              <Link href="/patient/appointments" className="btn btn-primary btn-sm mobile-touch-target">
                <FaPlus aria-hidden="true" /> Book New
              </Link>
            </div>
          </div>

          {error && (
            <div role="alert" className="badge-red" style={{ display: "flex", alignItems: "center", gap: "8px", padding: "10px 14px", borderRadius: "8px", fontSize: "13px", marginBottom: "16px", textTransform: "none" }}>
              <span>{error}</span>
            </div>
          )}

          {/* KPIs */}
          <div className="grid-4" style={{ marginBottom: "12px" }}>
            <div className="kpi-card" style={{ "--kpi-color": "var(--blue)" }}>
              <div className="kpi-value">{appointments.length}</div>
              <div className="kpi-label">Total</div>
            </div>
            <div className="kpi-card" style={{ "--kpi-color": "var(--amber)" }}>
              <div className="kpi-value">{appointments.filter(a => a.status === "PENDING" || a.status === "APPROVED").length}</div>
              <div className="kpi-label">Upcoming</div>
            </div>
            <div className="kpi-card" style={{ "--kpi-color": "var(--emerald)" }}>
              <div className="kpi-value">{appointments.filter(a => a.status === "COMPLETED").length}</div>
              <div className="kpi-label">Completed</div>
            </div>
            <div className="kpi-card" style={{ "--kpi-color": "var(--rose)" }}>
              <div className="kpi-value">{appointments.filter(a => a.status === "CANCELLED" || a.status === "REJECTED").length}</div>
              <div className="kpi-label">Cancelled</div>
            </div>
          </div>

          {/* Filters */}
          <div className="card" style={{ padding: "14px 16px", marginBottom: "16px" }}>
            <div style={{ display: "flex", gap: "12px", flexWrap: "wrap", alignItems: "center", justifyContent: "space-between" }}>
              <div className="search-bar" style={{ minWidth: "220px", flex: 1 }}>
                <FaSearch style={{ color: "var(--text-muted)" }} aria-hidden="true" />
                <input
                  aria-label="Search appointments by doctor, specialization, or reason"
                  placeholder="Search by doctor, specialization, reason..."
                  value={search}
                  onChange={e => setSearch(e.target.value)}
                />
              </div>
              <div style={{ display: "flex", gap: "8px", flexWrap: "wrap" }} role="group" aria-label="Filter appointments by status">
                {["ALL", "PENDING", "APPROVED", "COMPLETED", "REJECTED"].map(s => (
                  <button
                    key={s}
                    type="button"
                    onClick={() => setStatusFilter(s)}
                    aria-pressed={statusFilter === s}
                    className={`btn btn-sm mobile-touch-target ${statusFilter === s ? "btn-primary" : "btn-secondary"}`}
                  >
                    {s}
                  </button>
                ))}
              </div>
            </div>
          </div>

          {/* Appointments Grid */}
          {loading ? (
            <MobileSkeleton lines={4} />
          ) : filtered.length === 0 ? (
            <MobileEmptyState
              icon={<FaCalendarAlt aria-hidden="true" />}
              title="No appointments found"
              description={
                appointments.length === 0
                  ? "You haven't booked any appointments yet."
                  : "Try adjusting your search or filter."
              }
              action={
                appointments.length === 0 ? (
                  <Link href="/patient/appointments" className="btn btn-primary mobile-touch-target">
                    Book Your First Appointment
                  </Link>
                ) : null
              }
            />
          ) : (
            <div className="grid-2">
              {filtered.map((item) => {
                const doctor = doctorMap[item.doctorId];
                return (
                  <div key={item.id} className="card fade-in" style={{ position: "relative", overflow: "hidden", display: "flex", flexDirection: "column", gap: "12px", borderTop: `3px solid ${
                    item.status === "COMPLETED" ? "var(--emerald)"
                      : item.status === "APPROVED" ? "var(--blue)"
                      : item.status === "PENDING" ? "var(--amber)"
                      : "var(--rose)"
                  }` }}>
                    <div style={{ display: "flex", justifyContent: "space-between", alignItems: "flex-start", gap: "8px" }}>
                      <div style={{ display: "flex", alignItems: "center", gap: 12, minWidth: 0 }}>
                        <div className="avatar avatar-blue">
                          {(doctor?.fullName || "D")[0]}
                        </div>
                        <div style={{ minWidth: 0 }}>
                          <h3 style={{ fontWeight: 700, color: "var(--text-primary)", fontSize: "14.5px" }}>
                            Dr. {doctor?.fullName || "Practitioner"}
                          </h3>
                          {doctor?.specialization && (
                            <span className="badge badge-blue" style={{ marginTop: "4px" }}>{doctor.specialization}</span>
                          )}
                        </div>
                      </div>
                      <span className={`badge ${STATUS_BADGE[item.status] || "badge-gray"}`}>{item.status}</span>
                    </div>

                    <div className="grid grid-cols-2 gap-2" style={{ background: "var(--surface-2)", borderRadius: "8px", padding: "10px", marginTop: "4px" }}>
                      <div>
                        <div style={{ fontSize: 10, color: "var(--text-muted)", textTransform: "uppercase", letterSpacing: "0.5px", marginBottom: "2px", fontWeight: "700" }}>Date</div>
                        <div style={{ fontSize: 13, color: "var(--text-primary)", fontWeight: 600 }}>{item.appointmentDate || "—"}</div>
                      </div>
                      <div>
                        <div style={{ fontSize: 10, color: "var(--text-muted)", textTransform: "uppercase", letterSpacing: "0.5px", marginBottom: "2px", fontWeight: "700" }}>Time</div>
                        <div style={{ fontSize: 13, color: "var(--text-primary)", fontWeight: 600 }}>{item.appointmentTime || "—"}</div>
                      </div>
                    </div>

                    <div style={{ display: "flex", alignItems: "center", justifyContent: "space-between", padding: "9px 11px", borderRadius: 8, background: "rgba(14,165,233,0.08)", border: "1px solid rgba(14,165,233,0.2)" }}>
                      <span style={{ color: "var(--text-secondary)", fontSize: 12 }}>Queue token</span>
                      <strong style={{ color: "var(--cyan)", fontSize: 16 }}>{item.tokenNumber ? `#${item.tokenNumber}` : "Not assigned"}</strong>
                    </div>

                    {item.reason && (
                      <div style={{ padding: "8px 10px", background: "rgba(255,255,255,0.02)", border: "1px dashed var(--border)", borderRadius: 8, fontSize: 12, color: "var(--text-secondary)", fontStyle: "italic" }}>
                        &quot;{item.reason}&quot;
                      </div>
                    )}
                  </div>
                );
              })}
            </div>
          )}
          {!loading && (
            <div style={{ fontSize: 12, color: "var(--text-muted)", marginTop: "12px" }}>
              Showing {filtered.length} of {appointments.length} appointments
            </div>
          )}
        </MobileContainer>
      </PatientAppShell>
    </ProtectedRoute>
  );
}
