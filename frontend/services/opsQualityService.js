const API_BASE = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080";

export async function fetchIpcSurveillance(facilityId = "DEFAULT") {
  const res = await fetch(
    `${API_BASE}/api/ipc/surveillance?facilityId=${encodeURIComponent(facilityId)}`,
    { credentials: "include" }
  );
  if (!res.ok) {
    throw new Error(`Failed to load IPC surveillance (${res.status})`);
  }
  return res.json();
}
