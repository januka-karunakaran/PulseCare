'use client';

import { useEffect, useState } from 'react';
import { fetchClaimsAnalytics } from '../../../services/insuranceService';

export default function RevenueOperationsPage() {
  const [analytics, setAnalytics] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchClaimsAnalytics()
      .then((a) => setAnalytics(a))
      .catch((err) => setError(err.message));
  }, []);

  return (
    <main className="p-6 space-y-6">
      <h1 className="text-2xl font-bold">Revenue Cycle, Reconciliation &amp; Analytics</h1>
      {error && <p className="text-red-600">{error}</p>}
      {analytics && (
        <section className="p-4 border rounded">
          <h2 className="font-semibold">Claims Analytics Summary</h2>
          <p>Total Claims: {analytics.totalClaims} | Clean Claims: {analytics.cleanClaims}</p>
          <p>Clean Claim Rate: {analytics.cleanClaimRateStatus === 'UNAVAILABLE' ? 'UNAVAILABLE' : `${analytics.cleanClaimRatePercent}%`}</p>
        </section>
      )}
    </main>
  );
}
