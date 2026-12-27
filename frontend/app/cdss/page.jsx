'use client';

import React, { useEffect, useState } from 'react';
import Link from 'next/link';
import { fetchCdssAlerts, fetchCdssAssessments } from '@/services/cdssService';

export default function CdssDashboardPage() {
  const [riskFilter, setRiskFilter] = useState('');
  const [assessments, setAssessments] = useState([]);
  const [alerts, setAlerts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    async function load() {
      setLoading(true);
      setError('');
      try {
        const [aRes, alRes] = await Promise.all([
          fetchCdssAssessments(riskFilter),
          fetchCdssAlerts('OPEN'),
        ]);
        if (!active) return;
        setAssessments(aRes?.content || []);
        setAlerts(alRes?.content || []);
      } catch (err) {
        if (active) setError(err.message || 'Unable to load CDSS data');
      } finally {
        if (active) setLoading(false);
      }
    }
    load();
    return () => { active = false; };
  }, [riskFilter]);

  return (
    <main className="min-h-screen bg-slate-50 p-4 md:p-8">
      <div className="mx-auto max-w-6xl space-y-6">
        <header className="flex flex-col gap-3 rounded-xl border border-slate-200 bg-white p-6 shadow-sm md:flex-row md:items-center md:justify-between">
          <div>
            <h1 className="text-2xl font-bold text-slate-900">Clinical Decision Support (CDSS)</h1>
            <p className="mt-1 text-sm text-slate-600">
              NEWS2 Deterioration Monitoring — Decision support only; qualified clinical judgment and emergency protocols take precedence.
            </p>
          </div>
          <nav className="flex flex-wrap gap-2 text-sm">
            <Link href="/cdss/observations" className="rounded-lg bg-slate-900 px-3 py-2 text-white">Observations</Link>
            <Link href="/cdss/news2" className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-slate-700">NEWS2</Link>
            <Link href="/cdss/alerts" className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-slate-700">Alerts</Link>
            <Link href="/cdss/governance" className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-slate-700">Governance</Link>
          </nav>
        </header>

        {error && (
          <div className="rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-800" role="alert">
            {error}
          </div>
        )}

        <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
          <div className="mb-4 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
            <h2 className="text-lg font-semibold text-slate-900">Recent Risk Assessments</h2>
            <select
              aria-label="Filter by risk level"
              value={riskFilter}
              onChange={(e) => setRiskFilter(e.target.value)}
              className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
            >
              <option value="">All Risk Levels</option>
              <option value="HIGH">HIGH</option>
              <option value="MEDIUM">MEDIUM</option>
              <option value="LOW_MEDIUM">LOW_MEDIUM</option>
              <option value="LOW">LOW</option>
            </select>
          </div>

          {loading ? (
            <p className="text-sm text-slate-500">Loading clinical risk assessments...</p>
          ) : assessments.length === 0 ? (
            <p className="text-sm text-slate-500">No risk assessments recorded for the selected filter.</p>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-left text-sm">
                <thead className="border-b text-xs uppercase text-slate-500">
                  <tr>
                    <th className="py-2 pr-4">Patient</th>
                    <th className="py-2 pr-4">Department</th>
                    <th className="py-2 pr-4">NEWS2</th>
                    <th className="py-2 pr-4">Risk</th>
                    <th className="py-2">Rule Version</th>
                  </tr>
                </thead>
                <tbody className="divide-y">
                  {assessments.map((item) => (
                    <tr key={item.id}>
                      <td className="py-2 pr-4 font-medium">{item.patientId}</td>
                      <td className="py-2 pr-4">{item.department || 'General'}</td>
                      <td className="py-2 pr-4">{item.totalScore}</td>
                      <td className="py-2 pr-4 font-semibold">{item.riskLevel}</td>
                      <td className="py-2 text-slate-600">{item.ruleVersion}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>

        <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
          <h2 className="mb-3 text-lg font-semibold text-slate-900">Open Clinical Alerts ({alerts.length})</h2>
          {alerts.length === 0 ? (
            <p className="text-sm text-slate-500">No open clinical deterioration alerts.</p>
          ) : (
            <ul className="space-y-2 text-sm">
              {alerts.map((al) => (
                <li key={al.id} className="flex items-center justify-between rounded-lg border border-slate-100 bg-slate-50 p-3">
                  <span>Patient <strong>{al.patientId}</strong> — NEWS2 {al.news2Score} ({al.severity})</span>
                  <Link href="/cdss/alerts" className="font-medium text-blue-700 hover:underline">Manage</Link>
                </li>
              ))}
            </ul>
          )}
        </section>
      </div>
    </main>
  );
}
