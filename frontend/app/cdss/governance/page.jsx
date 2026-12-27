'use client';

import React, { useEffect, useState } from 'react';
import Link from 'next/link';
import {
  activateCdssRule,
  approveCdssRule,
  createCdssRuleDraft,
  fetchCdssRules,
} from '@/services/cdssService';

export default function CdssGovernancePage() {
  const [rules, setRules] = useState([]);
  const [ruleVersion, setRuleVersion] = useState('');
  const [mediumThreshold, setMediumThreshold] = useState('5');
  const [highThreshold, setHighThreshold] = useState('7');
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  async function loadRules() {
    setError('');
    try {
      const data = await fetchCdssRules();
      setRules(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err.message);
    }
  }

  useEffect(() => {
    loadRules();
  }, []);

  async function handleCreateDraft(e) {
    e.preventDefault();
    setError('');
    setNotice('');
    try {
      await createCdssRuleDraft({
        ruleVersion: ruleVersion.trim(),
        lowMediumThreshold: 3,
        mediumThreshold: Number(mediumThreshold),
        highThreshold: Number(highThreshold),
      });
      setRuleVersion('');
      setNotice('Created DRAFT rule version.');
      await loadRules();
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleApprove(id) {
    setError('');
    setNotice('');
    try {
      await approveCdssRule(id, 'Clinical governance approved');
      setNotice('Rule approved.');
      await loadRules();
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleActivate(id) {
    setError('');
    setNotice('');
    try {
      await activateCdssRule(id);
      setNotice('Rule activated.');
      await loadRules();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <main className="min-h-screen bg-slate-50 p-4 md:p-8">
      <div className="mx-auto max-w-5xl space-y-6">
        <div className="flex items-center justify-between">
          <h1 className="text-2xl font-bold text-slate-900">CDSS Clinical Rule Governance</h1>
          <Link href="/cdss" className="text-sm font-medium text-blue-700 hover:underline">Back to Dashboard</Link>
        </div>

        {error && <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-800" role="alert">{error}</div>}
        {notice && <div className="rounded-lg border border-emerald-200 bg-emerald-50 p-3 text-sm text-emerald-800">{notice}</div>}

        <form onSubmit={handleCreateDraft} className="grid gap-4 rounded-xl border bg-white p-6 shadow-sm sm:grid-cols-3">
          <div>
            <label className="block text-xs font-medium text-slate-700">Rule Version</label>
            <input value={ruleVersion} onChange={(e) => setRuleVersion(e.target.value)} placeholder="NEWS2-RCP-2017-v2" className="mt-1 w-full rounded-lg border px-3 py-2 text-sm" required />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-700">Medium Threshold</label>
            <input type="number" value={mediumThreshold} onChange={(e) => setMediumThreshold(e.target.value)} className="mt-1 w-full rounded-lg border px-3 py-2 text-sm" required />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-700">High Threshold</label>
            <input type="number" value={highThreshold} onChange={(e) => setHighThreshold(e.target.value)} className="mt-1 w-full rounded-lg border px-3 py-2 text-sm" required />
          </div>
          <div className="sm:col-span-3">
            <button type="submit" className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-medium text-white">Create DRAFT Rule (ADMIN)</button>
          </div>
        </form>

        <section className="space-y-3">
          {rules.length === 0 ? (
            <p className="text-sm text-slate-500">No rule versions found.</p>
          ) : (
            rules.map((r) => (
              <div key={r.id} className="flex flex-wrap items-center justify-between gap-3 rounded-xl border bg-white p-5 shadow-sm">
                <div>
                  <p className="font-semibold text-slate-900">{r.ruleVersion} — <span className="text-blue-700">{r.status}</span></p>
                  <p className="text-xs text-slate-500">{r.specificationReference} | Approved by: {r.approvedByUserId || 'Pending'}</p>
                </div>
                <div className="flex gap-2">
                  {r.status === 'DRAFT' && (
                    <button onClick={() => handleApprove(r.id)} className="rounded-lg bg-blue-700 px-3 py-1.5 text-xs font-medium text-white">Approve</button>
                  )}
                  {r.status === 'APPROVED' && (
                    <button onClick={() => handleActivate(r.id)} className="rounded-lg bg-emerald-700 px-3 py-1.5 text-xs font-medium text-white">Activate</button>
                  )}
                </div>
              </div>
            ))
          )}
        </section>
      </div>
    </main>
  );
}
