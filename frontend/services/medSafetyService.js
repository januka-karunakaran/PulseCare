const API_BASE = process.env.NEXT_PUBLIC_API_BASE || process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api';

function authHeaders() {
  const token = typeof window !== 'undefined' ? localStorage.getItem('token') : null;
  return {
    'Content-Type': 'application/json',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
  };
}

async function handleResponse(res, fallback) {
  if (res.status === 401 || res.status === 403) {
    throw new Error('PERMISSION_DENIED: Authorized clinical or pharmacy role required.');
  }
  if (!res.ok) {
    const text = await res.text().catch(() => '');
    throw new Error(text || fallback);
  }
  return res.json();
}

export async function fetchProviderStatus() {
  const res = await fetch(`${API_BASE}/medication-safety/provider-status`, { headers: authHeaders() });
  return handleResponse(res, 'Failed to load knowledge provider status');
}

export async function fetchPatientMedicationProfile(patientId) {
  const res = await fetch(`${API_BASE}/medication-safety/profile/${encodeURIComponent(patientId)}`, {
    headers: authHeaders(),
  });
  return handleResponse(res, 'Failed to load patient medication profile');
}

export async function runMedicationSafetyAssessment(patientId, medications) {
  const res = await fetch(`${API_BASE}/medication-safety/assess`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify({ patientId, medications }),
  });
  return handleResponse(res, 'Failed to run medication safety assessment');
}

export async function fetchMedSafetyAlerts(status = '') {
  const qs = status ? `?status=${encodeURIComponent(status)}` : '';
  const res = await fetch(`${API_BASE}/medication-safety/alerts${qs}`, { headers: authHeaders() });
  return handleResponse(res, 'Failed to load medication safety alerts');
}

export async function submitPharmacistReview(alertId, notes) {
  const res = await fetch(`${API_BASE}/medication-safety/alerts/${encodeURIComponent(alertId)}/pharmacist-review`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify({ notes }),
  });
  return handleResponse(res, 'Failed to record pharmacist review');
}

export async function submitPrescriberAcknowledge(alertId, decision) {
  const res = await fetch(`${API_BASE}/medication-safety/alerts/${encodeURIComponent(alertId)}/prescriber-acknowledge`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify({ decision }),
  });
  return handleResponse(res, 'Failed to acknowledge alert');
}

export async function submitMedSafetyOverride(alertId, reason) {
  const res = await fetch(`${API_BASE}/medication-safety/alerts/${encodeURIComponent(alertId)}/override`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify({ reason }),
  });
  return handleResponse(res, 'Failed to record override');
}

export async function fetchReconciliationHistory(patientId) {
  const res = await fetch(`${API_BASE}/medication-safety/reconciliation/patient/${encodeURIComponent(patientId)}`, {
    headers: authHeaders(),
  });
  return handleResponse(res, 'Failed to load reconciliation history');
}

export async function startReconciliationSession(payload) {
  const res = await fetch(`${API_BASE}/medication-safety/reconciliation`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify(payload),
  });
  return handleResponse(res, 'Failed to start reconciliation session');
}
