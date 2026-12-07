const API_BASE = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api';

function authHeaders() {
  const token = typeof window !== 'undefined' ? localStorage.getItem('token') : null;
  return {
    'Content-Type': 'application/json',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
  };
}

export async function fetchModalities() {
  const res = await fetch(`${API_BASE}/radiology/modalities`, { headers: authHeaders() });
  if (!res.ok) throw new Error('Failed to load modalities');
  return res.json();
}

export async function fetchProcedures() {
  const res = await fetch(`${API_BASE}/radiology/procedures`, { headers: authHeaders() });
  if (!res.ok) throw new Error('Failed to load procedures');
  return res.json();
}

export async function fetchRadiologyAnalytics() {
  const res = await fetch(`${API_BASE}/radiology/analytics/summary`, { headers: authHeaders() });
  if (!res.ok) throw new Error('Failed to load analytics');
  return res.json();
}

export async function createRadiologyOrder(payload) {
  const res = await fetch(`${API_BASE}/radiology/orders`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify(payload),
  });
  if (!res.ok) throw new Error('Failed to create radiology order');
  return res.json();
}

export async function fetchTechnologistWorklist() {
  const res = await fetch(`${API_BASE}/radiology/technologist/worklist`, { headers: authHeaders() });
  if (!res.ok) throw new Error('Failed to load technologist worklist');
  return res.json();
}

export async function fetchViewerSummary(accessionNumber) {
  const res = await fetch(`${API_BASE}/radiology/viewer/${accessionNumber}`, { headers: authHeaders() });
  if (!res.ok) throw new Error('Failed to load viewer metadata');
  return res.json();
}
