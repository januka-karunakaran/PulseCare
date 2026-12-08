const API_BASE = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api';

function authHeaders() {
  const token = typeof window !== 'undefined' ? localStorage.getItem('token') : null;
  return {
    'Content-Type': 'application/json',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
  };
}

export async function fetchPayers() {
  const res = await fetch(`${API_BASE}/insurance/payers`, { headers: authHeaders() });
  if (!res.ok) throw new Error('Failed to load payers');
  return res.json();
}

export async function fetchClaimsAnalytics() {
  const res = await fetch(`${API_BASE}/insurance/analytics/summary`, { headers: authHeaders() });
  if (!res.ok) throw new Error('Failed to load claims analytics');
  return res.json();
}

export async function createInsuranceClaim(payload) {
  const res = await fetch(`${API_BASE}/insurance/claims`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify(payload),
  });
  if (!res.ok) throw new Error('Failed to create claim');
  return res.json();
}
