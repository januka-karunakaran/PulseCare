'use client';

import { useState } from 'react';

export default function EdTriagePage() {
  const [visitId, setVisitId] = useState('');
  const [category, setCategory] = useState('');
  const [complaint, setComplaint] = useState('');
  const [error, setError] = useState('');

  function handleSubmit(e) {
    e.preventDefault();
    if (!visitId.trim() || !category) {
      setError('Visit ID and clinician-selected triage category are required.');
      return;
    }
    setError('');
  }

  return (
    <main className="p-6 max-w-3xl mx-auto">
      <h1 className="text-2xl font-semibold mb-4">ED Clinician Triage Assessment</h1>
      <form onSubmit={handleSubmit} className="space-y-4 border p-4 rounded">
        <input value={visitId} onChange={(e) => setVisitId(e.target.value)} placeholder="ED Visit ID" className="w-full border px-3 py-2 rounded" />
        <select value={category} onChange={(e) => setCategory(e.target.value)} className="w-full border px-3 py-2 rounded">
          <option value="">Select Clinician-Assigned Category</option>
          <option value="CAT_1">Category 1 — Immediate</option>
          <option value="CAT_2">Category 2 — Emergent</option>
          <option value="CAT_3">Category 3 — Urgent</option>
          <option value="CAT_4">Category 4 — Less Urgent</option>
          <option value="CAT_5">Category 5 — Non-Urgent</option>
        </select>
        <textarea value={complaint} onChange={(e) => setComplaint(e.target.value)} placeholder="Chief Complaint" className="w-full border px-3 py-2 rounded" />
        {error && <div role="alert" className="p-3 bg-red-50 text-red-700 rounded text-sm">{error}</div>}
        <button type="submit" className="px-4 py-2 bg-blue-600 text-white rounded">Sign Triage Assessment</button>
      </form>
    </main>
  );
}
