'use client';

import { useState } from 'react';
import { submitTransportRequest } from '../../../services/transportService';

export default function CrewHandoverPage() {
  const [patientId, setPatientId] = useState('');
  const [category, setCategory] = useState('INTERFACILITY');
  const [clinicalReason, setClinicalReason] = useState('');
  const [statusMessage, setStatusMessage] = useState('');

  async function handleSubmit(e) {
    e.preventDefault();
    setStatusMessage('');
    try {
      const created = await submitTransportRequest({
        requestNumber: `TR-REQ-${Date.now()}`,
        patientId,
        category,
        requestedPriority: 'ROUTINE',
        clinicalReason,
        idempotencyKey: `tr-idem-${Date.now()}`,
      });
      setStatusMessage(`Transport request submitted: ${created.requestNumber}`);
    } catch (err) {
      setStatusMessage(err.message);
    }
  }

  return (
    <main className="p-6 space-y-6">
      <h1 className="text-2xl font-bold">Crew &amp; Clinical Handover Workflow</h1>
      <div className="p-3 bg-amber-50 border border-amber-300 rounded text-sm">
        Manual observations only (MANUAL_NOT_LIVE). Dual clinician/crew signatures required for handover completion.
      </div>
      <form onSubmit={handleSubmit} className="space-y-4 max-w-md">
        <input className="w-full border p-2 rounded" placeholder="Patient ID" value={patientId} onChange={(e) => setPatientId(e.target.value)} required />
        <select className="w-full border p-2 rounded" value={category} onChange={(e) => setCategory(e.target.value)}>
          <option value="EMERGENCY">EMERGENCY</option>
          <option value="INTERFACILITY">INTERFACILITY</option>
          <option value="SCHEDULED">SCHEDULED</option>
          <option value="INTERNAL">INTERNAL</option>
        </select>
        <textarea className="w-full border p-2 rounded" placeholder="Clinical Reason" value={clinicalReason} onChange={(e) => setClinicalReason(e.target.value)} required />
        <button type="submit" className="px-4 py-2 bg-blue-600 text-white rounded">Submit Transport Request</button>
      </form>
      {statusMessage && <p className="text-sm font-medium">{statusMessage}</p>}
    </main>
  );
}
