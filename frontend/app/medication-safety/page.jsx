'use client';

import React, { useEffect, useState } from 'react';
import Link from 'next/link';
import {
  fetchPatientMedicationProfile,
  fetchProviderStatus,
} from '@/services/medSafetyService';

export default function MedicationSafetyDashboardPage() {
  const [provider, setProvider] = useState(null);
  const [patientId, setPatientId] = useState('');
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchProviderStatus()
      .then(setProvider)
      .catch((err) => setError(err.message));
  }, []);

  async function handleLookup(e) {
    e.preventDefault();
    if (!patientId.trim()) return;
    setLoading(true);
    setError('');
    try {
      const data = await fetchPatientMedicationProfile(patientId.trim());
      setProfile(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="min-h-screen bg-slate-50 p-4 md:p-8">
      <div className="mx-auto max-w-6xl space-y-6">
        <header className="flex flex-col gap-3 rounded-xl border border-slate-200 bg-white p-6 shadow-sm md:flex-row md:items-center md:justify-between">
          <div>
            <h1 className="text-2xl font-bold text-slate-900">Advanced Medication Safety System</h1>
            <p className="mt-1 text-sm text-slate-600">
              Decision support only — prescribers and pharmacists retain full clinical authority.
            </p>
          </div>
          <nav className="flex flex-wrap gap-2 text-sm">
            <Link href="/medication-safety/review" className="rounded-lg bg-slate-900 px-3 py-2 text-white">Review &amp; Reconciliation</Link>
          </nav>
        </header>

        {provider && (
          <div className="rounded-lg border border-amber-200 bg-amber-50 p-4 text-sm text-amber-900">
            Knowledge Provider Status: <strong>{provider.status}</strong> ({provider.providerName}) — {provider.disclaimer}
          </div>
        )}

        {error && (
          <div className="rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-800" role="alert">
            {error}
          </div>
        )}

        <form onSubmit={handleLookup} className="flex flex-col gap-3 rounded-xl border bg-white p-5 shadow-sm sm:flex-row">
          <input
            placeholder="Enter Patient ID for Medication & Allergy Profile"
            value={patientId}
            onChange={(e) => setPatientId(e.target.value)}
            className="flex-1 rounded-lg border px-3 py-2 text-sm"
            required
          />
          <button type="submit" className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-medium text-white">
            {loading ? 'Loading...' : 'Load Patient Profile'}
          </button>
        </form>

        {profile && (
          <section className="grid gap-6 md:grid-cols-2">
            <div className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
              <h2 className="text-lg font-semibold text-slate-900">Allergy Status</h2>
              <p className="mt-1 text-xs font-semibold text-blue-700">{profile.allergyDocumentationState}</p>
              {profile.allergyRecords?.length === 0 ? (
                <p className="mt-3 text-sm text-slate-500">No allergy records documented (never treated as confirmed NKA).</p>
              ) : (
                <ul className="mt-3 space-y-2 text-sm">
                  {profile.allergyRecords.map((a) => (
                    <li key={a.id} className="rounded-lg border bg-slate-50 p-3">
                      <strong>{a.substance || 'NKA Confirmed'}</strong> — {a.reaction || 'N/A'} ({a.verificationStatus})
                    </li>
                  ))}
                </ul>
              )}
            </div>

            <div className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
              <h2 className="text-lg font-semibold text-slate-900">Prescriptions ({profile.prescriptions?.length || 0})</h2>
              {profile.prescriptions?.length === 0 ? (
                <p className="mt-3 text-sm text-slate-500">No prescriptions found for this patient.</p>
              ) : (
                <ul className="mt-3 space-y-2 text-sm">
                  {profile.prescriptions.map((p) => (
                    <li key={p.id} className="rounded-lg border bg-slate-50 p-3">
                      {(p.medicines || []).join(', ')} — {p.dosageInstructions || 'See notes'}
                    </li>
                  ))}
                </ul>
              )}
            </div>
          </section>
        )}
      </div>
    </main>
  );
}
