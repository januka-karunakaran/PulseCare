'use client';

import { useState } from 'react';
import { orService } from '../../../services/orService';

export default function IntraopPacuPage() {
  const [caseId, setCaseId] = useState('');
  const [events, setEvents] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  async function loadTimeline(e) {
    e.preventDefault();
    setError('');
    if (!caseId.trim()) {
      setError('Case ID is required.');
      return;
    }
    setLoading(true);
    try {
      const data = await orService.getTimeline(caseId.trim());
      setEvents(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err.message || 'Failed to load intraoperative timeline');
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="p-6 max-w-4xl mx-auto">
      <h1 className="text-2xl font-semibold mb-2">Intraoperative Timeline & PACU Handoff</h1>
      <p className="text-xs text-amber-700 bg-amber-50 p-2 rounded mb-4">
        Telemetry Notice: All anesthesia and intraoperative entries are MANUAL / NOT LIVE unless a verified gateway is connected.
      </p>
      <form onSubmit={loadTimeline} className="flex gap-2 mb-4">
        <input
          value={caseId}
          onChange={(e) => setCaseId(e.target.value)}
          placeholder="Enter Case ID"
          className="flex-1 border px-3 py-2 rounded"
        />
        <button type="submit" disabled={loading} className="px-4 py-2 bg-blue-600 text-white rounded">
          {loading ? 'Loading...' : 'Load Timeline'}
        </button>
      </form>
      {error && <div role="alert" className="p-3 mb-4 bg-red-50 text-red-700 rounded text-sm">{error}</div>}
      <div className="space-y-2">
        {events.map((ev) => (
          <div key={ev.id} className="p-3 border rounded flex justify-between text-sm">
            <div>
              <span className="font-medium">{ev.eventType}</span>
              {ev.notes && <span className="text-gray-600 ml-2">— {ev.notes}</span>}
            </div>
            <span className="text-xs text-gray-500">{ev.actorId} | {ev.occurredAt}</span>
          </div>
        ))}
      </div>
    </main>
  );
}
