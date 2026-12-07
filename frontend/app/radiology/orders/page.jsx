'use client';

import { useState } from 'react';
import { createRadiologyOrder } from '../../../services/radiologyService';

export default function RadiologyOrdersPage() {
  const [patientId, setPatientId] = useState('');
  const [procedureCode, setProcedureCode] = useState('');
  const [priority, setPriority] = useState('ROUTINE');
  const [clinicalIndication, setClinicalIndication] = useState('');
  const [statusMessage, setStatusMessage] = useState('');

  async function handleSubmit(e) {
    e.preventDefault();
    setStatusMessage('');
    try {
      const created = await createRadiologyOrder({
        patientId,
        procedureCode,
        priority,
        clinicalIndication,
        idempotencyKey: `ord-${Date.now()}`,
      });
      setStatusMessage(`Order created: ${created.accessionNumber || created.id}`);
    } catch (err) {
      setStatusMessage(err.message);
    }
  }

  return (
    <main className="p-6 space-y-6">
      <h1 className="text-2xl font-bold">Clinician Radiology Ordering</h1>
      <form onSubmit={handleSubmit} className="space-y-4 max-w-md">
        <input className="w-full border p-2 rounded" placeholder="Patient ID" value={patientId} onChange={(e) => setPatientId(e.target.value)} required />
        <input className="w-full border p-2 rounded" placeholder="Procedure Code" value={procedureCode} onChange={(e) => setProcedureCode(e.target.value)} required />
        <select className="w-full border p-2 rounded" value={priority} onChange={(e) => setPriority(e.target.value)}>
          <option value="ROUTINE">ROUTINE</option>
          <option value="URGENT">URGENT</option>
          <option value="STAT">STAT</option>
        </select>
        <textarea className="w-full border p-2 rounded" placeholder="Clinical Indication" value={clinicalIndication} onChange={(e) => setClinicalIndication(e.target.value)} required />
        <button type="submit" className="px-4 py-2 bg-blue-600 text-white rounded">Submit Order</button>
      </form>
      {statusMessage && <p className="text-sm font-medium">{statusMessage}</p>}
    </main>
  );
}
