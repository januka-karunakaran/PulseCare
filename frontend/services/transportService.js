const API_BASE = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api';

function authHeaders() {
  const token = typeof window !== 'undefined' ? localStorage.getItem('token') : null;
  return {
    'Content-Type': 'application/json',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
  };
}

export async function fetchTransportAnalytics() {
  const res = await fetch(`${API_BASE}/transport/analytics/summary`, { headers: authHeaders() });
  if (!res.ok) throw new Error('Failed to load transport analytics');
  return res.json();
}

export async function fetchDispatchQueue() {
  const res = await fetch(`${API_BASE}/transport/dispatch/queue`, { headers: authHeaders() });
  if (!res.ok) throw new Error('Failed to load dispatch queue');
  return res.json();
}

export async function submitTransportRequest(payload) {
  const res = await fetch(`${API_BASE}/transport/requests`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify(payload),
  });
  if (!res.ok) throw new Error('Failed to submit transport request');
  return res.json();
}
