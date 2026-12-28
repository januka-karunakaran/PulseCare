'use client';

import React, { useEffect, useState } from 'react';
import Link from 'next/link';
import {
  fetchMedSafetyAlerts,
  runMedicationSafetyAssessment,
  startReconciliationSession,
  submitMedSafetyOverride,
  submitPharmacistReview,
  submitPrescriberAcknowledge,
} from '@/services/medSafetyService';

export default function MedicationSafetyReviewPage() {
  const [patientId, setPatientId] = useState('');
  const [genericName, setGenericName] = useState('');
  const [strength, setStrength] = useState('');
  const [form, setForm] = useState('TABLET');
  const [assessment, setAssessment] = useState(null);
  const [alerts, setAlerts] = useState([]);
  const [rationale, setRationale] = useState('');
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  async function loadAlerts() {
    try {
      const res = await fetchMedSafetyAlerts();
      setAlerts(res?.content || []);
    } catch (err) {
      setError(err.message);
    }
  }

  useEffect(() => {
    loadAlerts();
  }, []);

  async function handleAssess(e) {
    e.preventDefault();
    setError('');
    setNotice('');
    try {
      const res = await runMedicationSafetyAssessment(patientId.trim(), [
        { genericName: genericName.trim(), strength: strength.trim(), form },
      ]);
      setAssessment(res);
      setNotice('Medication safety assessment completed.');
      await loadAlerts();
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleReconcile() {
    setError('');
    setNotice('');
    if (!patientId.trim() || !genericName.trim()) {
      setError('Patient ID and medication generic name are required.');
      return;
    }
    try {
      const session = await startReconciliationSession({
        patientId: patientId.trim(),
        listSource: 'PATIENT_REPORTED',
        reportedMedications: [{ genericName: genericName.trim(), strength: strength.trim(), form }],
      });
      setNotice(`Reconciliation session ${session.id} created (${session.discrepancies?.length || 0} discrepancies).`);
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleAlertAction(fn, msg) {
    setError('');
    setNotice('');
    try {
      await fn();
      setNotice(msg);
      await loadAlerts();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <main className="min-h-screen bg-slate-50 p-4 md:p-8">
      <div className="mx-auto max-w-6xl space-y-6">
        <div className="flex items-center justify-between">
          <h1 className="text-2xl font-bold text-slate-900">Medication Safety Review &amp; Reconciliation</h1>
          <Link href="/medication-safety" className="text-sm font-medium text-blue-700 hover:underline">Back to Dashboard</Link>
        </div>

        {error && <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-800" role="alert">{error}</div>}
        {notice && <div className="rounded-lg border border-emerald-200 bg-emerald-50 p-3 text-sm text-emerald-800">{notice}</div>}

        <form onSubmit={handleAssess} className="grid gap-4 rounded-xl border bg-white p-6 shadow-sm sm:grid-cols-4">
          <input placeholder="Patient ID" value={patientId} onChange={(e) => setPatientId(e.target.value)} className="rounded-lg border px-3 py-2 text-sm" required />
          <input placeholder="Generic Name" value={genericName} onChange={(e) => setGenericName(e.target.value)} className="rounded-lg border px-3 py-2 text-sm" required />
          <input placeholder="Strength (e.g. 500mg)" value={strength} onChange={(e) => setStrength(e.target.value)} className="rounded-lg border px-3 py-2 text-sm" />
          <select value={form} onChange={(e) => setForm(e.target.value)} className="rounded-lg border px-3 py-2 text-sm">
            <option value="TABLET">TABLET</option>
            <option value="CAPSULE">CAPSULE</option>
            <option value="INJECTION">INJECTION</option>
            <option value="SYRUP">SYRUP</option>
          </select>
          <div className="flex gap-3 sm:col-span-4">
            <button type="submit" className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-medium text-white">Run Safety Assessment</button>
            <button type="button" onClick={handleReconcile} className="rounded-lg border border-slate-300 px-4 py-2 text-sm">Start Reconciliation</button>
          </div>
        </form>

        {assessment && (
          <section className="rounded-xl border bg-white p-6 shadow-sm space-y-2 text-sm">
            <h2 className="text-lg font-semibold text-slate-900">Assessment Outcome</h2>
            <p>Incomplete Assessment: <strong>{assessment.incompleteAssessment ? 'YES (Provider NOT_CONFIGURED or missing allergies)' : 'NO'}</strong></p>
            <p>Allergy State: {assessment.allergyAssessment?.documentationState}</p>
            <p>Knowledge Provider: {assessment.interactionAssessment?.providerStatus} ({assessment.interactionAssessment?.knowledgeSource})</p>
          </section>
        )}

        <section className="space-y-3 rounded-xl border bg-white p-6 shadow-sm">
          <h2 className="text-lg font-semibold text-slate-900">Safety Alerts ({alerts.length})</h2>
          <input
            placeholder="Review / Override rationale (min 10 chars for override)"
            value={rationale}
            onChange={(e) => setRationale(e.target.value)}
            className="w-full rounded-lg border px-3 py-2 text-sm"
          />
          {alerts.length === 0 ? (
            <p className="text-sm text-slate-500">No medication safety alerts.</p>
          ) : (
            alerts.map((al) => (
              <div key={al.id} className="flex flex-wrap items-center justify-between gap-2 rounded-lg border bg-slate-50 p-4 text-sm">
                <div>
                  <p className="font-semibold">{al.patientId} — {al.alertType} ({al.severity})</p>
                  <p className="text-xs text-slate-600">{al.summary} | Status: {al.status} | Source: {al.knowledgeSource}</p>
                </div>
                <div className="flex flex-wrap gap-2">
                  <button
                    type="button"
                    onClick={() => handleAlertAction(() => submitPharmacistReview(al.id, rationale || 'Pharmacist verified'), 'Pharmacist review recorded.')}
                    className="rounded-lg bg-blue-700 px-3 py-1.5 text-xs text-white"
                  >
                    Pharmacist Review
                  </button>
                  <button
                    type="button"
                    onClick={() => handleAlertAction(() => submitPrescriberAcknowledge(al.id, rationale || 'Prescriber acknowledged'), 'Prescriber acknowledgement recorded.')}
                    className="rounded-lg bg-emerald-700 px-3 py-1.5 text-xs text-white"
                  >
                    Prescriber Ack
                  </button>
                  <button
                    type="button"
                    onClick={() => handleAlertAction(() => submitMedSafetyOverride(al.id, rationale), 'Clinical override recorded.')}
                    className="rounded-lg bg-slate-900 px-3 py-1.5 text-xs text-white"
                  >
                    Override
                  </button>
                </div>
              </div>
            ))
          )}
        </section>
      </div>
    </main>
  );
}
