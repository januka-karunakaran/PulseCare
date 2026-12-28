"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import ProtectedRoute from "@/app/components/ProtectedRoute";
import DashboardCard from "@/app/components/DashboardCard";
import SilentLogin from "@/app/components/SilentLogin";
import PatientAppShell from "@/app/components/mobile/PatientAppShell";
import {
  MobileContainer,
  MobileActionButton,
  MobileSkeleton,
  MobileEmptyState,
} from "@/app/components/mobile/MobilePrimitives";
import {
  getPatientDashboardSummary,
  getAppointmentHistory,
} from "@/services/patientDashboardService";
import { getUser } from "@/utils/auth";
import {
  AreaChart,
  Area,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
} from "recharts";
import {
  FaCalendarAlt,
  FaPrescription,
  FaFileMedical,
  FaBell,
  FaExclamationCircle,
} from "react-icons/fa";

const COLORS = ["#3b82f6", "#10b981", "#f59e0b", "#ef4444"];

export default function PatientDashboard() {
  const router = useRouter();
  const user = getUser();
  const [summary, setSummary] = useState(null);
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const loadData = async () => {
      try {
        const [summaryData, historyData] = await Promise.all([
          getPatientDashboardSummary(),
          getAppointmentHistory(7)
        ]);
        setSummary(summaryData);
        setHistory(historyData);
      } catch (err) {
        setError(err.message || "Failed to load dashboard data");
      } finally {
        setLoading(false);
      }
    };

    loadData();
  }, []);

  if (loading) {
    return (
      <ProtectedRoute allowedRoles={["PATIENT"]}>
        <SilentLogin />
        <PatientAppShell title="Patient Dashboard" subtitle="Loading your care summary...">
          <MobileContainer>
            <MobileSkeleton lines={4} />
          </MobileContainer>
        </PatientAppShell>
      </ProtectedRoute>
    );
  }

  const statusData = [
    { name: "Completed", value: summary?.healthStats?.completedAppointments || 0 },
    { name: "Upcoming", value: summary?.healthStats?.upcomingAppointments || 0 },
    { name: "Cancelled", value: summary?.healthStats?.cancelledAppointments || 0 },
  ];

  return (
    <ProtectedRoute allowedRoles={["PATIENT"]}>
      <SilentLogin />
      <PatientAppShell
        title={`Welcome back, ${user?.fullName || "Patient"}`}
        subtitle="Track your health journey, prescriptions, and consult bookings"
      >
        <MobileContainer>
          {/* Header Action Bar */}
          <div className="flex flex-wrap items-center justify-between gap-3 mb-4">
            <div className="flex flex-wrap gap-2">
              <MobileActionButton onClick={() => router.push("/patient/appointments")}>
                <FaCalendarAlt aria-hidden="true" /> Book Appointment
              </MobileActionButton>
              <MobileActionButton variant="secondary" onClick={() => router.push("/portal/records")}>
                <FaFileMedical aria-hidden="true" /> Records
              </MobileActionButton>
              <MobileActionButton variant="secondary" onClick={() => router.push("/patient/my-prescriptions")}>
                <FaPrescription aria-hidden="true" /> Medications
              </MobileActionButton>
              <MobileActionButton variant="secondary" onClick={() => router.push("/patient/reminders")}>
                <FaBell aria-hidden="true" /> Reminders
              </MobileActionButton>
            </div>
          </div>

          {error && (
            <div
              role="alert"
              className="badge-red fade-in"
              style={{
                display: "flex",
                alignItems: "center",
                gap: "8px",
                padding: "10px 14px",
                borderRadius: "8px",
                fontSize: "13px",
                textTransform: "none",
                marginBottom: "14px",
              }}
            >
              <FaExclamationCircle style={{ fontSize: "16px", flexShrink: 0 }} aria-hidden="true" />
              <span>{error}</span>
            </div>
          )}

          {/* KPIs */}
          <div className="grid-4">
            <DashboardCard
              title="Appointments"
              value={summary?.healthStats?.totalAppointments || 0}
              subtitle="Total visits"
              color="var(--blue)"
            />
            <DashboardCard
              title="Prescriptions"
              value={summary?.healthStats?.totalPrescriptions || 0}
              subtitle={`${summary?.healthStats?.activePrescriptions || 0} active`}
              color="var(--emerald)"
            />
            <DashboardCard
              title="Completion"
              value={`${summary?.healthStats?.appointmentCompletionRate?.toFixed(0) || 0}%`}
              subtitle="Attendance rate"
              color="var(--purple)"
            />
            <DashboardCard
              title="Upcoming"
              value={summary?.healthStats?.upcomingAppointments || 0}
              subtitle="Next scheduled"
              color="var(--amber)"
            />
          </div>

          {/* Next Appointment + Status Section */}
          <div className="grid grid-cols-1 lg:grid-cols-3 gap-4 mt-4">
            {/* Highlight Card */}
            <div
              className="card fade-in lg:col-span-2"
              style={{
                display: "flex",
                flexDirection: "column",
                gap: "16px",
                borderLeft: "4px solid var(--blue)",
                background: "var(--surface)",
              }}
            >
              <div style={{ display: "flex", justifyContent: "space-between", alignItems: "flex-start" }}>
                <div>
                  <h2 style={{ fontSize: "18px", fontWeight: "800", color: "var(--text)" }}>Next Appointment</h2>
                  <p style={{ fontSize: "12px", color: "var(--text-secondary)", marginTop: "2px" }}>
                    Don&apos;t forget your upcoming checkup!
                  </p>
                </div>
                <div
                  style={{
                    width: "36px",
                    height: "36px",
                    borderRadius: "8px",
                    background: "rgba(59,130,246,0.12)",
                    display: "flex",
                    alignItems: "center",
                    justifyContent: "center",
                    color: "var(--blue)",
                  }}
                >
                  <FaCalendarAlt aria-hidden="true" />
                </div>
              </div>

              {summary?.upcomingAppointments?.length > 0 ? (
                <div
                  style={{
                    display: "flex",
                    flexWrap: "wrap",
                    justifyContent: "space-between",
                    alignItems: "center",
                    gap: "16px",
                    background: "var(--surface-2)",
                    borderRadius: "12px",
                    padding: "16px",
                  }}
                >
                  <div style={{ display: "flex", alignItems: "center", gap: "12px" }}>
                    <div
                      style={{
                        height: "46px",
                        width: "46px",
                        borderRadius: "10px",
                        background: "linear-gradient(135deg, var(--blue), var(--cyan))",
                        color: "white",
                        display: "flex",
                        alignItems: "center",
                        justifyContent: "center",
                        fontSize: "16px",
                        fontWeight: "700",
                      }}
                    >
                      Dr
                    </div>
                    <div>
                      <h3 style={{ fontSize: "15px", fontWeight: "700", color: "var(--text)" }}>
                        {summary.upcomingAppointments[0].doctorName}
                      </h3>
                      <p style={{ fontSize: "12px", color: "var(--text-muted)" }}>
                        {summary.upcomingAppointments[0].doctorSpecialization}
                      </p>
                    </div>
                  </div>
                  <div style={{ display: "flex", gap: "24px", flexWrap: "wrap" }}>
                    <div>
                      <span
                        style={{
                          display: "block",
                          fontSize: "10px",
                          fontWeight: "700",
                          textTransform: "uppercase",
                          color: "var(--text-muted)",
                          marginBottom: "2px",
                        }}
                      >
                        Date
                      </span>
                      <span style={{ fontSize: "13px", fontWeight: "600", color: "var(--text)" }}>
                        {summary.upcomingAppointments[0].appointmentDate}
                      </span>
                    </div>
                    <div>
                      <span
                        style={{
                          display: "block",
                          fontSize: "10px",
                          fontWeight: "700",
                          textTransform: "uppercase",
                          color: "var(--text-muted)",
                          marginBottom: "2px",
                        }}
                      >
                        Time
                      </span>
                      <span style={{ fontSize: "13px", fontWeight: "600", color: "var(--text)" }}>
                        {summary.upcomingAppointments[0].appointmentTime}
                      </span>
                    </div>
                  </div>
                  <MobileActionButton onClick={() => router.push("/patient/my-appointments")}>
                    View Details
                  </MobileActionButton>
                </div>
              ) : (
                <MobileEmptyState
                  title="No upcoming appointments"
                  description="Schedule a visit with an available specialist whenever you need care."
                  action={
                    <MobileActionButton onClick={() => router.push("/patient/appointments")}>
                      Book Now
                    </MobileActionButton>
                  }
                />
              )}
            </div>

            {/* Status Pie Chart */}
            <div className="card fade-in" style={{ display: "flex", flexDirection: "column", gap: "12px" }}>
              <h3 style={{ fontSize: "15px", fontWeight: "700" }}>Visit Status</h3>
              <div style={{ width: "100%", height: 130, position: "relative" }}>
                <ResponsiveContainer>
                  <PieChart>
                    <Pie
                      data={statusData}
                      dataKey="value"
                      nameKey="name"
                      outerRadius={56}
                      innerRadius={40}
                      paddingAngle={4}
                    >
                      {statusData.map((entry, index) => (
                        <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                      ))}
                    </Pie>
                  </PieChart>
                </ResponsiveContainer>
              </div>
              <div style={{ display: "flex", flexWrap: "wrap", justifyContent: "space-between", gap: "6px", fontSize: "11px", color: "var(--text-muted)" }}>
                {statusData.map((entry, index) => (
                  <div key={entry.name} style={{ display: "flex", alignItems: "center", gap: "4px" }}>
                    <div style={{ height: "8px", width: "8px", borderRadius: "50%", backgroundColor: COLORS[index % COLORS.length] }}></div>
                    <span>{entry.name}: <strong>{entry.value}</strong></span>
                  </div>
                ))}
              </div>
            </div>
          </div>

          {/* Lower Grid (Prescriptions & Trends) */}
          <div className="grid-2 mt-4">
            {/* Prescriptions */}
            <div className="card fade-in" style={{ display: "flex", flexDirection: "column", gap: "16px" }}>
              <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                <h3 style={{ fontSize: "15px", fontWeight: "700" }}>Recent Prescriptions</h3>
                <button
                  type="button"
                  onClick={() => router.push("/patient/my-prescriptions")}
                  className="mobile-touch-target"
                  style={{ background: "none", border: "none", color: "var(--cyan)", fontSize: "12px", cursor: "pointer", fontWeight: "600" }}
                >
                  View All
                </button>
              </div>

              <div style={{ display: "flex", flexDirection: "column", gap: "12px" }}>
                {summary?.activePrescriptions?.slice(0, 2).map((presc) => (
                  <button
                    key={presc.prescriptionId}
                    type="button"
                    onClick={() => router.push("/patient/my-prescriptions")}
                    style={{
                      display: "flex",
                      gap: "12px",
                      textAlign: "left",
                      width: "100%",
                      background: "var(--surface-2)",
                      border: "1px solid var(--border)",
                      borderRadius: "12px",
                      padding: "12px",
                      cursor: "pointer",
                      transition: "all 0.12s",
                    }}
                    className="hover-card mobile-touch-target"
                  >
                    <div
                      style={{
                        width: "36px",
                        height: "36px",
                        borderRadius: "8px",
                        background: "rgba(16,185,129,0.1)",
                        color: "var(--emerald)",
                        display: "flex",
                        alignItems: "center",
                        justifyContent: "center",
                        fontSize: "16px",
                        flexShrink: 0,
                      }}
                    >
                      <FaPrescription aria-hidden="true" />
                    </div>
                    <div style={{ flex: 1, minWidth: 0 }}>
                      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "flex-start", gap: "8px" }}>
                        <h4 style={{ fontSize: "13.5px", fontWeight: "700", color: "var(--text)" }}>{presc.doctorName}</h4>
                        <span style={{ fontSize: "10px", color: "var(--text-muted)", flexShrink: 0 }}>{presc.medicineCount} Medicines</span>
                      </div>
                      <p style={{ fontSize: "11px", color: "var(--text-muted)", marginTop: "2px" }}>{presc.doctorSpecialization}</p>
                      <p style={{ fontSize: "12px", color: "var(--text-secondary)", marginTop: "6px", fontStyle: "italic", whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" }}>
                        &quot;{presc.medicines}&quot;
                      </p>
                    </div>
                  </button>
                ))}
                {(!summary?.activePrescriptions || summary.activePrescriptions.length === 0) && (
                  <div style={{ textAlign: "center", padding: "24px 0", color: "var(--text-muted)", fontSize: "13px" }}>
                    No active prescriptions found.
                  </div>
                )}
              </div>
            </div>

            {/* Trends */}
            <div className="card fade-in" style={{ display: "flex", flexDirection: "column", gap: "16px" }}>
              <h3 style={{ fontSize: "15px", fontWeight: "700" }}>Visit Trends</h3>
              <div style={{ width: "100%", height: 180 }}>
                <ResponsiveContainer>
                  <AreaChart data={history}>
                    <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="var(--border)" />
                    <XAxis dataKey="date" axisLine={false} tickLine={false} tick={{ fontSize: 10, fill: "var(--text-secondary)" }} />
                    <YAxis axisLine={false} tickLine={false} tick={{ fontSize: 10, fill: "var(--text-secondary)" }} />
                    <Tooltip contentStyle={{ background: "var(--surface-2)", border: "1px solid var(--border)" }} />
                    <Area type="monotone" dataKey="appointmentCount" stroke="var(--emerald)" strokeWidth={2} fill="var(--emerald)" fillOpacity={0.08} />
                  </AreaChart>
                </ResponsiveContainer>
              </div>
            </div>
          </div>
        </MobileContainer>
      </PatientAppShell>
    </ProtectedRoute>
  );
}
