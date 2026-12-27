'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import {
  fetchPatientObservations,
  recordCdssObservation,
  triggerNews2Assessment,
} from '@/services/cdssService';

export default function CdssObservationsPage() {
  const [patientId, setPatientId] = useState('');
  const [department, setDepartment] = useState('WARD_A');
  const [respiratoryRate, setRespiratoryRate] = useState('16');
  const [oxygenSaturation, setOxygenSaturation] = useState('98');
  const [oxygenSaturationScale, setOxygenSaturationScale] = useState('SCALE_1');
  const [supplementalOxygen, setSupplementalOxygen] = useState(false);
  const [systolicBp, setSystolicBp] = useState('120');
  const [heartRate, setHeartRate] = useState('76');
  const [temperature, setTemperature] = useState('36.8');
  const [consciousnessLevel, setConsciousnessLevel] = useState('ALERT');
  const [history, setHistory] = useState([]);
  const [statusMsg, setStatusMsg] = useState('');
  const [error, setError] = useState('');

  async function loadHistory(pid) {
    if (!pid.trim()) return;
    setError('');
    try {
      const data = await fetchPatientObservations(pid.trim());
      setHistory(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setStatusMsg('');
    if (!patientId.trim()) {
      setError('Patient ID is required.');
      return;
    }
    try {
      const saved = await recordCdssObservation({
        patientId: patientId.trim(),
        department,
        respiratoryRate: Number(respiratoryRate),
        oxygenSaturation: Number(oxygenSaturation),
        oxygenSaturationScale,
        supplementalOxygen,
        systolicBp: Number(systolicBp),
        heartRate: Number(heartRate),
        temperature: Number(temperature),
        consciousnessLevel,
      });
      await triggerNews2Assessment(saved.id);
      setStatusMsg(`Recorded observation ${saved.id} and generated NEWS2 assessment.`);
      await loadHistory(patientId);
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <main className="min-h-screen bg-slate-50 p-4 md:p-8">
      <div className="mx-auto max-w-5xl space-y-6">
        <div className="flex items-center justify-between">
          <h1 className="text-2xl font-bold text-slate-900">CDSS Patient Observations</h1>
          <Link href="/cdss" className="text-sm font-medium text-blue-700 hover:underline">Back to Dashboard</Link>
        </div>

        {error && <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-800" role="alert">{error}</div>}
        {statusMsg && <div className="rounded-lg border border-emerald-200 bg-emerald-50 p-3 text-sm text-emerald-800">{statusMsg}</div>}

        <form onSubmit={handleSubmit} className="grid gap-4 rounded-xl border border-slate-200 bg-white p-6 shadow-sm sm:grid-cols-2">
          <div>
            <label className="block text-xs font-medium text-slate-700">Patient ID</label>
            <input value={patientId} onChange={(e) => setPatientId(e.target.value)} className="mt-1 w-full rounded-lg border px-3 py-2 text-sm" required />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-700">Department</label>
            <input value={department} onChange={(e) => setDepartment(e.target.value)} className="mt-1 w-full rounded-lg border px-3 py-2 text-sm" />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-700">Respiratory Rate (breaths/min)</label>
            <input type="number" value={respiratoryRate} onChange={(e) => setRespiratoryRate(e.target.value)} className="mt-1 w-full rounded-lg border px-3 py-2 text-sm" required />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-700">SpO2 (%)</label>
            <input type="number" value={oxygenSaturation} onChange={(e) => setOxygenSaturation(e.target.value)} className="mt-1 w-full rounded-lg border px-3 py-2 text-sm" required />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-700">SpO2 Scale (Explicit)</label>
            <select value={oxygenSaturationScale} onChange={(e) => setOxygenSaturationScale(e.target.value)} className="mt-1 w-full rounded-lg border px-3 py-2 text-sm">
              <option value="SCALE_1">Scale 1 (Standard)</option>
              <option value="SCALE_2_HYPERCAPNIC">Scale 2 (Hypercapnic Respiratory Failure)</option>
            </select>
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-700">Consciousness (ACVPU)</label>
            <select value={consciousnessLevel} onChange={(e) => setConsciousnessLevel(e.target.value)} className="mt-1 w-full rounded-lg border px-3 py-2 text-sm">
              <option value="ALERT">Alert (A)</option>
              <option value="CONFUSION">New Confusion (C)</option>
              <option value="VOICE">Voice (V)</option>
              <option value="PAIN">Pain (P)</option>
              <option value="UNRESPONSIVE">Unresponsive (U)</option>
            </select>
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-700">Systolic BP (mmHg)</label>
            <input type="number" value={systolicBp} onChange={(e) => setSystolicBp(e.target.value)} className="mt-1 w-full rounded-lg border px-3 py-2 text-sm" required />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-700">Pulse Rate (bpm)</label>
            <input type="number" value={heartRate} onChange={(e) => setHeartRate(e.target.value)} className="mt-1 w-full rounded-lg border px-3 py-2 text-sm" required />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-700">Temperature (°C)</label>
            <input type="number" step="0.1" value={temperature} onChange={(e) => setTemperature(e.target.value)} className="mt-1 w-full rounded-lg border px-3 py-2 text-sm" required />
          </div>
          <div className="flex items-center gap-2 pt-5">
            <input id="suppO2" type="checkbox" checked={supplementalOxygen} onChange={(e) => setSupplementalOxygen(e.target.checked)} />
            <label htmlFor="suppO2" className="text-sm text-slate-700">On Supplemental Oxygen</label>
          </div>
          <div className="flex gap-3 sm:col-span-2">
            <button type="submit" className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-medium text-white">Submit Observation &amp; Assess</button>
            <button type="button" onClick={() => loadHistory(patientId)} className="rounded-lg border border-slate-300 px-4 py-2 text-sm">Load Patient History</button>
          </div>
        </form>

        <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
          <h2 className="mb-3 text-lg font-semibold text-slate-900">Observation History ({history.length})</h2>
          {history.length === 0 ? (
            <p className="text-sm text-slate-500">Enter a Patient ID and click Load Patient History.</p>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-left text-sm">
                <thead className="border-b text-xs uppercase text-slate-500">
                  <tr>
                    <th className="py-2 pr-3">Observed At</th>
                    <th className="py-2 pr-3">RR</th>
                    <th className="py-2 pr-3">SpO2</th>
                    <th className="py-2 pr-3">BP</th>
                    <th className="py-2 pr-3">Pulse</th>
                    <th className="py-2 pr-3">Temp</th>
                    <th className="py-2">ACVPU</th>
                  </tr>
                </thead>
                <tbody className="divide-y">
                  {history.map((o) => (
                    <tr key={o.id}>
                      <td className="py-2 pr-3">{o.observedAt}</td>
                      <td className="py-2 pr-3">{o.respiratoryRate ?? 'MISSING'}</td>
                      <td className="py-2 pr-3">{o.oxygenSaturation != null ? `${o.oxygenSaturation}%` : 'MISSING'}</td>
                      <td className="py-2 pr-3">{o.systolicBp ?? 'MISSING'}</td>
                      <td className="py-2 pr-3">{o.heartRate ?? 'MISSING'}</td>
                      <td className="py-2 pr-3">{o.temperature ?? 'MISSING'}</td>
                      <td className="py-2">{o.consciousnessLevel || 'MISSING'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      </div>
    </main>
  );
}
