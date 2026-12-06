'use client';

import { useState } from 'react';
import { orService } from '../../../services/orService';

export default function PreopTeamPage() {
  const [caseId, setCaseId] = useState('');
  const [phase, setPhase] = useState('SIGN_IN');
  const [confirmedItems, setConfirmedItems] = useState({
    patientIdentity: false,
    siteAndProcedure: false,
    consentVerified: false,
  });
  const [statusMsg, setStatusMsg] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const selectedItems = Object.entries(confirmedItems)
    .filter(([, checked]) => checked)
    .map(([key]) => key);

  async function handleSign(e) {
    e.preventDefault();
    setError('');
    setStatusMsg('');
    if (!caseId.trim() || selectedItems.length === 0) {
      setError('Case ID and at least one explicitly acknowledged item are required.');
      return;
    }
    setSubmitting(true);
    try {
      await orService.signChecklist(caseId.trim(), phase, selectedItems);
      setStatusMsg(`Checklist ${phase} signed for case ${caseId.trim()}.`);
    } catch (err) {
      setError(err.message || 'Failed to sign checklist');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <main className="p-6 max-w-3xl mx-auto">
      <h1 className="text-2xl font-semibold mb-4">Preoperative & WHO Safety Checklist</h1>
      <form onSubmit={handleSign} className="space-y-4 border p-4 rounded">
        <div>
          <label className="block text-sm font-medium mb-1">Surgical Case ID</label>
          <input
            value={caseId}
            onChange={(e) => setCaseId(e.target.value)}
            placeholder="Enter Case ID"
            className="w-full border px-3 py-2 rounded"
          />
        </div>
        <div>
          <label className="block text-sm font-medium mb-1">Checklist Phase</label>
          <select value={phase} onChange={(e) => setPhase(e.target.value)} className="w-full border px-3 py-2 rounded">
            <option value="SIGN_IN">SIGN_IN (Before Anesthesia)</option>
            <option value="TIME_OUT">TIME_OUT (Before Incision)</option>
            <option value="SIGN_OUT">SIGN_OUT (Before Theatre Exit)</option>
          </select>
        </div>
        <div className="space-y-2">
          <label className="flex items-center gap-2 text-sm">
            <input type="checkbox" checked={confirmedItems.patientIdentity}
              onChange={(e) => setConfirmedItems({ ...confirmedItems, patientIdentity: e.target.checked })} />
            Patient identity verified
          </label>
          <label className="flex items-center gap-2 text-sm">
            <input type="checkbox" checked={confirmedItems.siteAndProcedure}
              onChange={(e) => setConfirmedItems({ ...confirmedItems, siteAndProcedure: e.target.checked })} />
            Procedure and surgical site/laterality verified
          </label>
          <label className="flex items-center gap-2 text-sm">
            <input type="checkbox" checked={confirmedItems.consentVerified}
              onChange={(e) => setConfirmedItems({ ...confirmedItems, consentVerified: e.target.checked })} />
            Consent reference verified
          </label>
        </div>
        {error && <div role="alert" className="p-3 bg-red-50 text-red-700 rounded text-sm">{error}</div>}
        {statusMsg && <div className="p-3 bg-green-50 text-green-700 rounded text-sm">{statusMsg}</div>}
        <button type="submit" disabled={submitting} className="px-4 py-2 bg-blue-600 text-white rounded disabled:opacity-50">
          {submitting ? 'Signing...' : 'Sign Checklist Phase'}
        </button>
      </form>
    </main>
  );
}
