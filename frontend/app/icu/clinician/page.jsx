'use client';

import { useState } from 'react';
import { icuService } from '../../../services/icuService';

export default function IcuClinicianPage() {
  const [encounterId, setEncounterId] = useState('');
  const [flowsheet, setFlowsheet] = useState(null);
  const [error, setError] = useState('');

  async function loadFlowsheet(e) {
    e.preventDefault();
    setError('');
    if (!encounterId.trim()) {
      setError('Encounter ID is required.');
      return;
    }
    try {
      const data = await icuService.getFlowsheet(encounterId.trim());
      setFlowsheet(data);
    } catch (err) {
      setError(err.message || 'Failed to load ICU flowsheet');
    }
  }

  return (
    <main className="p-6 max-w-4xl mx-auto">
      <h1 className="text-2xl font-semibold mb-2">ICU Clinician Workspace</h1>
      <p className="text-xs text-amber-700 bg-amber-50 p-2 rounded mb-4">
        Telemetry Notice: All ICU observations are MANUAL_NOT_LIVE unless a verified bedside gateway is connected.
      </p>
      <form onSubmit={loadFlowsheet} className="flex gap-2 mb-4">
        <input value={encounterId} onChange={(e) => setEncounterId(e.target.value)} placeholder="Enter Encounter ID" className="flex-1 border px-3 py-2 rounded" />
        <button type="submit" className="px-4 py-2 bg-blue-600 text-white rounded">Load Flowsheet</button>
      </form>
      {error && <div role="alert" className="p-3 mb-4 bg-red-50 text-red-700 rounded text-sm">{error}</div>}
      {flowsheet && (
        <div className="text-sm border p-3 rounded">
          Status: <strong>{flowsheet.dataStatus}</strong> ({flowsheet.observations?.length || 0} entries)
        </div>
      )}
    </main>
  );
}
