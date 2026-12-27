const API_BASE = process.env.NEXT_PUBLIC_API_BASE || process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api';

function authHeaders() {
  const token = typeof window !== 'undefined' ? localStorage.getItem('token') : null;
  return {
    'Content-Type': 'application/json',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
  };
}

async function handleResponse(res, fallbackMsg) {
  if (res.status === 401 || res.status === 403) {
    throw new Error('PERMISSION_DENIED: Authorized clinical role required.');
  }
  if (!res.ok) {
    const text = await res.text().catch(() => '');
    throw new Error(text || fallbackMsg);
  }
  return res.json();
}

export async function fetchCdssAssessments(riskLevel = '') {
  const qs = riskLevel ? `?riskLevel=${encodeURIComponent(riskLevel)}` : '';
  const res = await fetch(`${API_BASE}/cdss/dashboard/assessments${qs}`, { headers: authHeaders() });
  return handleResponse(res, 'Failed to load CDSS assessments');
}

export async function fetchCdssAlerts(status = '') {
  const qs = status ? `?status=${encodeURIComponent(status)}` : '';
  const res = await fetch(`${API_BASE}/cdss/dashboard/alerts${qs}`, { headers: authHeaders() });
  return handleResponse(res, 'Failed to load CDSS alerts');
}

export async function recordCdssObservation(payload) {
  const res = await fetch(`${API_BASE}/cdss/observations`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify(payload),
  });
  return handleResponse(res, 'Failed to record observation');
}

export async function fetchPatientObservations(patientId) {
  const res = await fetch(`${API_BASE}/cdss/observations/patient/${encodeURIComponent(patientId)}`, {
    headers: authHeaders(),
  });
  return handleResponse(res, 'Failed to load patient observations');
}

export async function triggerNews2Assessment(observationId) {
  const res = await fetch(`${API_BASE}/cdss/dashboard/assess/${encodeURIComponent(observationId)}`, {
    method: 'POST',
    headers: authHeaders(),
  });
  return handleResponse(res, 'Failed to calculate NEWS2 assessment');
}

export async function fetchPatientRiskHistory(patientId) {
  const res = await fetch(`${API_BASE}/cdss/dashboard/assessments/patient/${encodeURIComponent(patientId)}`, {
    headers: authHeaders(),
  });
  return handleResponse(res, 'Failed to load patient risk history');
}

export async function acknowledgeCdssAlert(alertId, notes) {
  const res = await fetch(`${API_BASE}/cdss/alerts/${encodeURIComponent(alertId)}/acknowledge`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify({ notes }),
  });
  return handleResponse(res, 'Failed to acknowledge alert');
}

export async function assignCdssAlert(alertId, payload) {
  const res = await fetch(`${API_BASE}/cdss/alerts/${encodeURIComponent(alertId)}/assign`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify(payload),
  });
  return handleResponse(res, 'Failed to assign alert');
}

export async function escalateCdssAlert(alertId, payload) {
  const res = await fetch(`${API_BASE}/cdss/alerts/${encodeURIComponent(alertId)}/escalate`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify(payload),
  });
  return handleResponse(res, 'Failed to escalate alert');
}

export async function overrideCdssAlert(alertId, payload) {
  const res = await fetch(`${API_BASE}/cdss/alerts/${encodeURIComponent(alertId)}/override`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify(payload),
  });
  return handleResponse(res, 'Failed to override alert');
}

export async function resolveCdssAlert(alertId, reason) {
  const res = await fetch(`${API_BASE}/cdss/alerts/${encodeURIComponent(alertId)}/resolve`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify({ reason }),
  });
  return handleResponse(res, 'Failed to resolve alert');
}

export async function fetchCdssRules() {
  const res = await fetch(`${API_BASE}/cdss/rules`, { headers: authHeaders() });
  return handleResponse(res, 'Failed to load CDSS rules');
}

export async function createCdssRuleDraft(payload) {
  const res = await fetch(`${API_BASE}/cdss/rules`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify(payload),
  });
  return handleResponse(res, 'Failed to create rule draft');
}

export async function approveCdssRule(ruleId, approvalNotes) {
  const res = await fetch(`${API_BASE}/cdss/rules/${encodeURIComponent(ruleId)}/approve`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify({ approvalNotes }),
  });
  return handleResponse(res, 'Failed to approve rule');
}

export async function activateCdssRule(ruleId) {
  const res = await fetch(`${API_BASE}/cdss/rules/${encodeURIComponent(ruleId)}/activate`, {
    method: 'POST',
    headers: authHeaders(),
  });
  return handleResponse(res, 'Failed to activate rule');
}
