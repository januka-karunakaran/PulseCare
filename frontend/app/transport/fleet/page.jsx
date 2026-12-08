'use client';

import { useEffect, useState } from 'react';
import { fetchTransportAnalytics } from '../../../services/transportService';

export default function TransportFleetAdminPage() {
  const [analytics, setAnalytics] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchTransportAnalytics()
      .then((a) => setAnalytics(a))
      .catch((err) => setError(err.message));
  }, []);

  return (
    <main className="p-6 space-y-6">
      <h1 className="text-2xl font-bold">Hospital Ambulance Fleet &amp; Crew Readiness</h1>
      <div className="p-3 bg-amber-50 border border-amber-300 rounded text-sm">
        External 1990 Suwa Seriya: <strong>NOT_CONNECTED</strong> | GPS/ETA: <strong>MANUAL_NOT_LIVE / UNAVAILABLE_NOT_CONFIGURED</strong>
      </div>
      {error && <p className="text-red-600">{error}</p>}
      {analytics && (
        <section className="p-4 border rounded">
          <h2 className="font-semibold">Dispatch Summary</h2>
          <p>Total Dispatches: {analytics.totalDispatches} | Completed: {analytics.completedDispatches}</p>
          <p>Completion Rate: {analytics.completionRateStatus === 'UNAVAILABLE' ? 'UNAVAILABLE' : `${analytics.completionRatePercent}%`}</p>
        </section>
      )}
    </main>
  );
}
