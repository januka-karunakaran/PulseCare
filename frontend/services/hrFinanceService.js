const API_BASE = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080";

export async function fetchFacilityEmployees(facilityId = "DEFAULT") {
  const res = await fetch(
    `${API_BASE}/api/hr/employees?facilityId=${encodeURIComponent(facilityId)}`,
    { credentials: "include" }
  );
  if (!res.ok) {
    throw new Error(`Failed to load employees (${res.status})`);
  }
  return res.json();
}
