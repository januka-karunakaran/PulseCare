'use client';

import { useEffect, useState } from 'react';
import { fetchPayers } from '../../../services/insuranceService';

export default function InsuranceAdminPage() {
  const [payers, setPayers] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchPayers()
      .then((data) => setPayers(data || []))
      .catch((err) => setError(err.message));
  }, []);

  return (
    <main className="p-6 space-y-6">
      <h1 className="text-2xl font-bold">Insurance Payer &amp; TPA Administration</h1>
      <div className="p-3 bg-amber-50 border border-amber-300 rounded text-sm">
        External Payer API: <strong>NOT_CONFIGURED</strong> — Manual/offline payer evidence workflow only.
      </div>
      {error && <p className="text-red-600">{error}</p>}
      <section className="p-4 border rounded">
        <h2 className="font-semibold">Registered Payers / TPAs ({payers.length})</h2>
        <ul className="list-disc pl-5">
          {payers.map((p) => (
            <li key={p.id}>{p.payerCode} - {p.name} ({p.connectivityMode})</li>
          ))}
        </ul>
      </section>
    </main>
  );
}
