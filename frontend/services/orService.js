const API_BASE = process.env.NEXT_PUBLIC_API_BASE || 'http://localhost:8080/api';

async function request(path, options = {}) {
  const token = typeof window !== 'undefined' ? localStorage.getItem('token') : null;
  const headers = {
    'Content-Type': 'application/json',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
    ...options.headers,
  };
  const res = await fetch(`${API_BASE}${path}`, { ...options, headers });
  if (!res.ok) {
    const text = await res.text();
    throw new Error(text || `Request failed (${res.status})`);
  }
  return res.json();
}

export const orService = {
  listRooms: (page = 0, size = 20) => request(`/or/rooms?page=${page}&size=${size}`),
  createRoom: (payload) => request('/or/rooms', { method: 'POST', body: JSON.stringify(payload) }),
  bookRoom: (payload) => request('/or/schedule', { method: 'POST', body: JSON.stringify(payload) }),
  signChecklist: (caseId, phase, items) =>
    request(`/or/checklists/${caseId}/${phase}/sign`, { method: 'POST', body: JSON.stringify(items) }),
  getTimeline: (caseId) => request(`/or/timeline/${caseId}`),
  getAnalyticsSummary: () => request('/or/analytics/summary'),
  getCaseCharges: (caseId) => request(`/or/billing/${caseId}/charges`),
};
