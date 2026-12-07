'use client';

import { useEffect, useState } from 'react';
import { edService } from '../../../services/edService';

export default function EdAdminPage() {
  const [summary, setSummary] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    edService.getAnalyticsSummary()
      .then((data) => { if (active) setSummary(data); })
      .catch((err) => { if (active) setError(err.message || 'Failed to load ED admin summary'); });
    return () => { active = false; };
  }, []);

  return (
    <main className="p-6 max-w-4xl mx-auto">
      <h1 className="text-2xl font-semibold mb-4">Emergency Department Administration</h1>
      {error && <div role="alert" className="p-3 mb-4 bg-red-50 text-red-700 rounded text-sm">{error}</div>}
      {summary && (
        <div className="p-4 border rounded">
          <div className="text-sm">Total ED Visits: <strong>{summary.totalVisits}</strong></div>
          <div className="text-xs text-gray-500">Data Status: {summary.dataStatus}</div>
        </div>
      )}
    </main>
  );
}
