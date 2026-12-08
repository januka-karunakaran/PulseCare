const API_BASE = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api';

function authHeaders() {
  const token = typeof window !== 'undefined' ? localStorage.getItem('token') : null;
  return {
    'Content-Type': 'application/json',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
  };
}

export async function fetchFhirCapabilities() {
  const res = await fetch(`${API_BASE}/ehr/fhir/r4/metadata`, { headers: authHeaders() });
  if (!res.ok) throw new Error('Failed to load FHIR capabilities');
  return res.json();
}

export async function createClinicalNoteDraft(payload) {
  const res = await fetch(`${API_BASE}/ehr/notes`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify(payload),
  });
  if (!res.ok) throw new Error('Failed to create clinical note draft');
  return res.json();
}
