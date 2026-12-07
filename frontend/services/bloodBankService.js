const API_BASE = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api';

function authHeaders() {
  const token = typeof window !== 'undefined' ? localStorage.getItem('token') : null;
  return {
    'Content-Type': 'application/json',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
  };
}

export async function fetchBloodComponents() {
  const res = await fetch(`${API_BASE}/blood-bank/components`, { headers: authHeaders() });
  if (!res.ok) throw new Error('Failed to load blood components');
  return res.json();
}

export async function fetchBloodBankAnalytics() {
  const res = await fetch(`${API_BASE}/blood-bank/analytics/summary`, { headers: authHeaders() });
  if (!res.ok) throw new Error('Failed to load blood bank analytics');
  return res.json();
}

export async function lookupBloodUnit(unitBarcode) {
  const res = await fetch(`${API_BASE}/blood-bank/units/${unitBarcode}`, { headers: authHeaders() });
  if (!res.ok) throw new Error('Failed to lookup blood unit');
  return res.json();
}

export async function createTransfusionRequest(payload) {
  const res = await fetch(`${API_BASE}/blood-bank/requests`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify(payload),
  });
  if (!res.ok) throw new Error('Failed to submit transfusion request');
  return res.json();
}
