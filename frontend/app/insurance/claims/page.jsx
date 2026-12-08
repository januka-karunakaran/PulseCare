'use client';

import { useState } from 'react';
import { createInsuranceClaim } from '../../../services/insuranceService';

export default function ClaimsWorkbenchPage() {
  const [patientId, setPatientId] = useState('');
  const [invoiceId, setInvoiceId] = useState('');
  const [payerCode, setPayerCode] = useState('');
  const [claimedAmount, setClaimedAmount] = useState('');
  const [statusMessage, setStatusMessage] = useState('');

  async function handleSubmit(e) {
    e.preventDefault();
    setStatusMessage('');
    try {
      const created = await createInsuranceClaim({
        claimNumber: `CLM-${Date.now()}`,
        patientId,
        invoiceId,
        payerCode,
        claimedAmount: Number(claimedAmount),
        currency: 'LKR',
        idempotencyKey: `clm-idem-${Date.now()}`,
      });
      setStatusMessage(`Draft claim created: ${created.claimNumber}`);
    } catch (err) {
      setStatusMessage(err.message);
    }
  }

  return (
    <main className="p-6 space-y-6">
      <h1 className="text-2xl font-bold">Claims Creation &amp; Submission Workbench</h1>
      <div className="p-3 bg-amber-50 border border-amber-300 rounded text-sm">
        Submissions are exported for manual payer submission (EXPORTED_FOR_MANUAL_SUBMISSION); no live insurer API.
      </div>
      <form onSubmit={handleSubmit} className="space-y-4 max-w-md">
        <input className="w-full border p-2 rounded" placeholder="Patient ID" value={patientId} onChange={(e) => setPatientId(e.target.value)} required />
        <input className="w-full border p-2 rounded" placeholder="Invoice ID" value={invoiceId} onChange={(e) => setInvoiceId(e.target.value)} required />
        <input className="w-full border p-2 rounded" placeholder="Payer Code" value={payerCode} onChange={(e) => setPayerCode(e.target.value)} required />
        <input className="w-full border p-2 rounded" type="number" step="0.01" placeholder="Claimed Amount (LKR)" value={claimedAmount} onChange={(e) => setClaimedAmount(e.target.value)} required />
        <button type="submit" className="px-4 py-2 bg-blue-600 text-white rounded">Create Draft Claim</button>
      </form>
      {statusMessage && <p className="text-sm font-medium">{statusMessage}</p>}
    </main>
  );
}
