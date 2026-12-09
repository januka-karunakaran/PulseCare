const API_BASE = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080";

export async function fetchPortalDashboard(patientId, facilityId = "DEFAULT") {
  const res = await fetch(
    `${API_BASE}/api/portal/dashboard?patientId=${encodeURIComponent(patientId)}&facilityId=${encodeURIComponent(facilityId)}`,
    { credentials: "include" }
  );
  if (!res.ok) {
    throw new Error(`Failed to load portal dashboard (${res.status})`);
  }
  return res.json();
}
