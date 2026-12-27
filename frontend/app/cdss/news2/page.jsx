'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import { fetchPatientRiskHistory } from '@/services/cdssService';

export default function CdssNews2Page() {
  const [patientId, setPatientId] = useState('');
  const [assessments, setAssessments] = useState([]);
  const [error, setError] = useState('');

  async function handleSearch(e) {
    e.preventDefault();
    setError('');
    try {
      const data = await fetchPatientRiskHistory(patientId.trim());
      setAssessments(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <main className="min-h-screen bg-slate-50 p-4 md:p-8">
      <div className="mx-auto max-w-5xl space-y-6">
        <div className="flex items-center justify-between">
          <h1 className="text-2xl font-bold text-slate-900">NEWS2 Patient Risk History</h1>
          <Link href="/cdss" className="text-sm font-medium text-blue-700 hover:underline">Back to Dashboard</Link>
        </div>

        <div className="rounded-lg border border-amber-200 bg-amber-50 p-4 text-sm text-amber-900">
          CLINICAL DECISION SUPPORT ONLY: NEWS2 scores support, and never replace, qualified clinical judgment or local emergency protocols.
        </div>

        {error && <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-800" role="alert">{error}</div>}

        <form onSubmit={handleSearch} className="flex flex-col gap-3 rounded-xl border bg-white p-4 sm:flex-row">
          <input
            placeholder="Enter Patient ID"
            value={patientId}
            onChange={(e) => setPatientId(e.target.value)}
            className="flex-1 rounded-lg border px-3 py-2 text-sm"
            required
          />
          <button type="submit" className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-medium text-white">Load NEWS2 History</button>
        </form>

        <section className="space-y-3">
          {assessments.length === 0 ? (
            <p className="text-sm text-slate-500">No NEWS2 risk assessments loaded.</p>
          ) : (
            assessments.map((a) => (
              <div key={a.id} className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <span className="text-lg font-bold text-slate-900">Total NEWS2: {a.totalScore} ({a.riskLevel})</span>
                  <span className="text-xs text-slate-500">Rule: {a.ruleVersion} | Assessed: {a.assessedAt}</span>
                </div>
                <p className="mt-2 text-xs text-slate-600">Assessed by: {a.assessedByUserId} | Encounter: {a.encounterId || 'N/A'}</p>
              </div>
            ))
          )}
        </section>
      </div>
    </main>
  );
}
