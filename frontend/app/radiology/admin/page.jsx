'use client';

import { useEffect, useState } from 'react';
import { fetchModalities, fetchProcedures, fetchRadiologyAnalytics } from '../../../services/radiologyService';

export default function RadiologyAdminPage() {
  const [modalities, setModalities] = useState([]);
  const [procedures, setProcedures] = useState([]);
  const [analytics, setAnalytics] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([fetchModalities(), fetchProcedures(), fetchRadiologyAnalytics()])
      .then(([m, p, a]) => {
        setModalities(m || []);
        setProcedures(p || []);
        setAnalytics(a);
      })
      .catch((err) => setError(err.message));
  }, []);

  return (
    <main className="p-6 space-y-6">
      <h1 className="text-2xl font-bold">Radiology Admin &amp; Modality Catalog</h1>
      {error && <p className="text-red-600">{error}</p>}
      {analytics && (
        <section className="p-4 border rounded">
          <h2 className="font-semibold">Analytics Summary</h2>
          <p>Total Orders: {analytics.totalOrders}</p>
          <p>Completion Rate: {analytics.completionRateStatus === 'UNAVAILABLE' ? 'UNAVAILABLE' : `${analytics.completionRatePercent}%`}</p>
        </section>
      )}
      <section className="p-4 border rounded">
        <h2 className="font-semibold">Modalities ({modalities.length})</h2>
        <ul className="list-disc pl-5">
          {modalities.map((m) => (
            <li key={m.id}>{m.modalityCode} - {m.modalityType} ({m.status})</li>
          ))}
        </ul>
      </section>
      <section className="p-4 border rounded">
        <h2 className="font-semibold">Procedures ({procedures.length})</h2>
        <ul className="list-disc pl-5">
          {procedures.map((p) => (
            <li key={p.id}>{p.procedureCode} - {p.procedureName}</li>
          ))}
        </ul>
      </section>
    </main>
  );
}
