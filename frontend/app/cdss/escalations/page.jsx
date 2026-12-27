'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import {
  escalateCdssAlert,
  overrideCdssAlert,
  resolveCdssAlert,
} from '@/services/cdssService';

export default function CdssEscalationsPage() {
  const [alertId, setAlertId] = useState('');
  const [target, setTarget] = useState('RAPID_RESPONSE_TEAM');
  const [overriddenRiskLevel, setOverriddenRiskLevel] = useState('LOW');
  const [reason, setReason] = useState('');
  const [statusMsg, setStatusMsg] = useState('');
  const [error, setError] = useState('');

  async function runAction(actionFn, successText) {
    setError('');
    setStatusMsg('');
    if (!alertId.trim()) {
      setError('Alert ID is required.');
      return;
    }
    try {
      await actionFn();
      setStatusMsg(successText);
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <main className="min-h-screen bg-slate-50 p-4 md:p-8">
      <div className="mx-auto max-w-4xl space-y-6">
        <div className="flex items-center justify-between">
          <h1 className="text-2xl font-bold text-slate-900">CDSS Escalation, Override &amp; Resolution</h1>
          <Link href="/cdss/alerts" className="text-sm font-medium text-blue-700 hover:underline">Back to Alerts</Link>
        </div>

        <div className="rounded-lg border border-amber-200 bg-amber-50 p-4 text-sm text-amber-900">
          Software escalation does not replace urgent bedside assessment or emergency protocols. Overrides require a documented clinical reason.
        </div>

        {error && <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-800" role="alert">{error}</div>}
        {statusMsg && <div className="rounded-lg border border-emerald-200 bg-emerald-50 p-3 text-sm text-emerald-800">{statusMsg}</div>}

        <div className="space-y-4 rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
          <div>
            <label className="block text-xs font-medium text-slate-700">Alert ID</label>
            <input value={alertId} onChange={(e) => setAlertId(e.target.value)} className="mt-1 w-full rounded-lg border px-3 py-2 text-sm" />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-700">Escalation Target</label>
            <input value={target} onChange={(e) => setTarget(e.target.value)} className="mt-1 w-full rounded-lg border px-3 py-2 text-sm" />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-700">Override Risk Level</label>
            <select value={overriddenRiskLevel} onChange={(e) => setOverriddenRiskLevel(e.target.value)} className="mt-1 w-full rounded-lg border px-3 py-2 text-sm">
              <option value="LOW">LOW</option>
              <option value="LOW_MEDIUM">LOW_MEDIUM</option>
              <option value="MEDIUM">MEDIUM</option>
              <option value="HIGH">HIGH</option>
            </select>
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-700">Clinical Reason (min 10 chars for override)</label>
            <textarea value={reason} onChange={(e) => setReason(e.target.value)} rows={3} className="mt-1 w-full rounded-lg border px-3 py-2 text-sm" />
          </div>
          <div className="flex flex-wrap gap-3">
            <button
              type="button"
              onClick={() => runAction(() => escalateCdssAlert(alertId.trim(), { target, reason }), `Escalated alert ${alertId} to ${target}.`)}
              className="rounded-lg bg-amber-600 px-4 py-2 text-sm font-medium text-white"
            >
              Escalate Alert
            </button>
            <button
              type="button"
              onClick={() => runAction(() => overrideCdssAlert(alertId.trim(), { overriddenRiskLevel, reason }), `Overrode alert ${alertId}.`)}
              className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-medium text-white"
            >
              Record Override
            </button>
            <button
              type="button"
              onClick={() => runAction(() => resolveCdssAlert(alertId.trim(), reason), `Resolved alert ${alertId}.`)}
              className="rounded-lg bg-emerald-700 px-4 py-2 text-sm font-medium text-white"
            >
              Resolve Alert
            </button>
          </div>
        </div>
      </div>
    </main>
  );
}
