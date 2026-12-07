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

export const edService = {
  getQueue: (page = 0, size = 20) => request(`/ed/queues?page=${page}&size=${size}`),
  getVitals: (visitId) => request(`/ed/vitals/${visitId}`),
  getAnalyticsSummary: () => request('/ed/analytics/summary'),
};
