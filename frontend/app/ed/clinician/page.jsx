'use client';

import { useState } from 'react';
import { edService } from '../../../services/edService';

export default function EdClinicianPage() {
  const [visitId, setVisitId] = useState('');
  const [vitals, setVitals] = useState([]);
  const [error, setError] = useState('');

  async function loadVitals(e) {
    e.preventDefault();
    setError('');
    if (!visitId.trim()) {
      setError('Visit ID is required.');
      return;
    }
    try {
      const data = await edService.getVitals(visitId.trim());
      setVitals(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err.message || 'Failed to load vitals');
    }
  }

  return (
    <main className="p-6 max-w-4xl mx-auto">
      <h1 className="text-2xl font-semibold mb-2">ED Clinician Workstation</h1>
      <p className="text-xs text-amber-700 bg-amber-50 p-2 rounded mb-4">
        Telemetry Notice: Vitals are MANUAL_NOT_LIVE unless a verified device gateway is connected.
      </p>
      <form onSubmit={loadVitals} className="flex gap-2 mb-4">
        <input value={visitId} onChange={(e) => setVisitId(e.target.value)} placeholder="Enter Visit ID" className="flex-1 border px-3 py-2 rounded" />
        <button type="submit" className="px-4 py-2 bg-blue-600 text-white rounded">Load Vitals</button>
      </form>
      {error && <div role="alert" className="p-3 mb-4 bg-red-50 text-red-700 rounded text-sm">{error}</div>}
      <div className="space-y-2">
        {vitals.map((v) => (
          <div key={v.id} className="p-3 border rounded flex justify-between text-sm">
            <span>{v.vitalType}: <strong>{v.value} {v.unit}</strong></span>
            <span className="text-xs text-gray-500">{v.dataSource} | {v.enteredBy}</span>
          </div>
        ))}
      </div>
    </main>
  );
}
