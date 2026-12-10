const API_BASE = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080";

export async function fetchSystemReadiness() {
  const res = await fetch(`${API_BASE}/api/readiness/status`, { credentials: "include" });
  if (!res.ok) {
    throw new Error(`Failed to load readiness status (${res.status})`);
  }
  return res.json();
}
