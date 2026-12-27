'use client';

import React, { useEffect, useState } from 'react';
import Link from 'next/link';
import {
  acknowledgeCdssAlert,
  assignCdssAlert,
  fetchCdssAlerts,
} from '@/services/cdssService';

export default function CdssAlertsPage() {
  const [statusFilter, setStatusFilter] = useState('');
  const [alerts, setAlerts] = useState([]);
  const [assignee, setAssignee] = useState('');
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  async function loadAlerts() {
    setError('');
    try {
      const res = await fetchCdssAlerts(statusFilter);
      setAlerts(res?.content || []);
    } catch (err) {
      setError(err.message);
    }
  }

  useEffect(() => {
    loadAlerts();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [statusFilter]);

  async function handleAcknowledge(id) {
    setError('');
    setNotice('');
    try {
      await acknowledgeCdssAlert(id, 'Reviewed by clinician');
      setNotice(`Alert ${id} acknowledged.`);
      await loadAlerts();
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleAssign(id) {
    setError('');
    setNotice('');
    if (!assignee.trim()) {
      setError('Enter a clinician ID or team to assign.');
      return;
    }
    try {
      await assignCdssAlert(id, { targetTeam: assignee.trim() });
      setNotice(`Alert ${id} assigned to ${assignee.trim()}.`);
      await loadAlerts();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <main className="min-h-screen bg-slate-50 p-4 md:p-8">
      <div className="mx-auto max-w-6xl space-y-6">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <h1 className="text-2xl font-bold text-slate-900">CDSS Clinical Alert Management</h1>
          <div className="flex gap-3 text-sm">
            <Link href="/cdss/escalations" className="rounded-lg border border-slate-300 bg-white px-3 py-2">Escalation &amp; Override</Link>
            <Link href="/cdss" className="rounded-lg bg-slate-900 px-3 py-2 text-white">Dashboard</Link>
          </div>
        </div>

        {error && <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-800" role="alert">{error}</div>}
        {notice && <div className="rounded-lg border border-emerald-200 bg-emerald-50 p-3 text-sm text-emerald-800">{notice}</div>}

        <div className="flex flex-col gap-3 rounded-xl border bg-white p-4 sm:flex-row sm:items-center sm:justify-between">
          <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)} className="rounded-lg border px-3 py-2 text-sm">
            <option value="">All Statuses</option>
            <option value="OPEN">OPEN</option>
            <option value="ASSIGNED">ASSIGNED</option>
            <option value="ACKNOWLEDGED">ACKNOWLEDGED</option>
            <option value="ESCALATED">ESCALATED</option>
            <option value="OVERRIDDEN">OVERRIDDEN</option>
            <option value="RESOLVED">RESOLVED</option>
          </select>
          <input
            placeholder="Assignee team / clinician ID"
            value={assignee}
            onChange={(e) => setAssignee(e.target.value)}
            className="rounded-lg border px-3 py-2 text-sm"
          />
        </div>

        <section className="space-y-3">
          {alerts.length === 0 ? (
            <p className="text-sm text-slate-500">No alerts found.</p>
          ) : (
            alerts.map((al) => (
              <div key={al.id} className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <div>
                    <p className="font-semibold text-slate-900">Patient {al.patientId} — NEWS2 {al.news2Score} ({al.severity})</p>
                    <p className="text-xs text-slate-500">Status: {al.status} | Rule: {al.ruleVersion} | Team: {al.assignedToTeam || 'Unassigned'}</p>
                  </div>
                  <div className="flex gap-2">
                    <button onClick={() => handleAcknowledge(al.id)} className="rounded-lg bg-blue-700 px-3 py-1.5 text-xs font-medium text-white">Acknowledge</button>
                    <button onClick={() => handleAssign(al.id)} className="rounded-lg border border-slate-300 px-3 py-1.5 text-xs font-medium">Assign</button>
                  </div>
                </div>
              </div>
            ))
          )}
        </section>
      </div>
    </main>
  );
}
