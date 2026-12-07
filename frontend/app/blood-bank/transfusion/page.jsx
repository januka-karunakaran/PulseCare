'use client';

import { useState } from 'react';
import { createTransfusionRequest } from '../../../services/bloodBankService';

export default function ClinicianTransfusionPage() {
  const [patientId, setPatientId] = useState('');
  const [componentCode, setComponentCode] = useState('RBC-LEUKO');
  const [clinicalIndication, setClinicalIndication] = useState('');
  const [statusMessage, setStatusMessage] = useState('');

  async function handleSubmit(e) {
    e.preventDefault();
    setStatusMessage('');
    try {
      const created = await createTransfusionRequest({
        requestNumber: `BB-REQ-${Date.now()}`,
        patientId,
        componentCode,
        clinicalIndication,
        idempotencyKey: `bb-idem-${Date.now()}`,
      });
      setStatusMessage(`Request submitted: ${created.requestNumber}`);
    } catch (err) {
      setStatusMessage(err.message);
    }
  }

  return (
    <main className="p-6 space-y-6">
      <h1 className="text-2xl font-bold">Clinician &amp; Nurse Transfusion Workflow</h1>
      <div className="p-3 bg-amber-50 border border-amber-300 rounded text-sm">
        Two-person bedside verification and approved institutional SOP required prior to transfusion start.
      </div>
      <form onSubmit={handleSubmit} className="space-y-4 max-w-md">
        <input className="w-full border p-2 rounded" placeholder="Patient ID" value={patientId} onChange={(e) => setPatientId(e.target.value)} required />
        <input className="w-full border p-2 rounded" placeholder="Component Code" value={componentCode} onChange={(e) => setComponentCode(e.target.value)} required />
        <textarea className="w-full border p-2 rounded" placeholder="Clinical Indication" value={clinicalIndication} onChange={(e) => setClinicalIndication(e.target.value)} required />
        <button type="submit" className="px-4 py-2 bg-blue-600 text-white rounded">Submit Transfusion Request</button>
      </form>
      {statusMessage && <p className="text-sm font-medium">{statusMessage}</p>}
    </main>
  );
}
