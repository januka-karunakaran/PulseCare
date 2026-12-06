'use client';

import { useEffect, useState } from 'react';
import { orService } from '../../../services/orService';

export default function OrAnalyticsPage() {
  const [summary, setSummary] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    orService.getAnalyticsSummary()
      .then((data) => {
        if (active) setSummary(data);
      })
      .catch((err) => {
        if (active) setError(err.message || 'Failed to load OR analytics');
      });
    return () => { active = false; };
  }, []);

  return (
    <main className="p-6 max-w-4xl mx-auto">
      <h1 className="text-2xl font-semibold mb-4">OR Analytics & Surgical Billing Summary</h1>
      {error && <div role="alert" className="p-3 mb-4 bg-red-50 text-red-700 rounded text-sm">{error}</div>}
      {summary && (
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
          <div className="p-4 border rounded">
            <div className="text-xs text-gray-500">Total Cases</div>
            <div className="text-xl font-semibold">{summary.totalCases}</div>
          </div>
          <div className="p-4 border rounded">
            <div className="text-xs text-gray-500">Cancelled Cases</div>
            <div className="text-xl font-semibold">{summary.cancelledCases}</div>
          </div>
          <div className="p-4 border rounded">
            <div className="text-xs text-gray-500">Cancellation Rate</div>
            <div className="text-xl font-semibold">{summary.cancellationRate}</div>
          </div>
          <div className="p-4 border rounded">
            <div className="text-xs text-gray-500">Data Status</div>
            <div className="text-xl font-semibold">{summary.dataStatus}</div>
          </div>
        </div>
      )}
    </main>
  );
}
