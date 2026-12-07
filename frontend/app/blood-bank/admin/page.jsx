'use client';

import { useEffect, useState } from 'react';
import { fetchBloodBankAnalytics, fetchBloodComponents } from '../../../services/bloodBankService';

export default function BloodBankAdminPage() {
  const [components, setComponents] = useState([]);
  const [analytics, setAnalytics] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([fetchBloodComponents(), fetchBloodBankAnalytics()])
      .then(([c, a]) => {
        setComponents(c || []);
        setAnalytics(a);
      })
      .catch((err) => setError(err.message));
  }, []);

  return (
    <main className="p-6 space-y-6">
      <h1 className="text-2xl font-bold">Blood Bank Administration &amp; Inventory</h1>
      <div className="p-3 bg-amber-50 border border-amber-300 rounded text-sm">
        External NBTS/LIS: <strong>NOT_CONFIGURED_MANUAL_RECEIPT</strong> | Storage Monitoring: <strong>MANUAL_NOT_LIVE</strong>
      </div>
      {error && <p className="text-red-600">{error}</p>}
      {analytics && (
        <section className="p-4 border rounded">
          <h2 className="font-semibold">Inventory Summary</h2>
          <p>Total Units: {analytics.totalUnits} | Available: {analytics.availableUnits} | Quarantined: {analytics.quarantinedUnits}</p>
          <p>Availability Rate: {analytics.availabilityRateStatus === 'UNAVAILABLE' ? 'UNAVAILABLE' : `${analytics.availabilityRatePercent}%`}</p>
        </section>
      )}
      <section className="p-4 border rounded">
        <h2 className="font-semibold">Governed Component Catalog ({components.length})</h2>
        <ul className="list-disc pl-5">
          {components.map((c) => (
            <li key={c.id}>{c.componentCode} - {c.name} (Policy Approved: {c.policyApproved ? 'YES' : 'NO'})</li>
          ))}
        </ul>
      </section>
    </main>
  );
}
