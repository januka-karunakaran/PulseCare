'use client';

import { useEffect, useState } from 'react';
import { icuService } from '../../../services/icuService';

export default function IcuAdminPage() {
  const [census, setCensus] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    icuService.getCensusSummary()
      .then((data) => { if (active) setCensus(data); })
      .catch((err) => { if (active) setError(err.message || 'Failed to load ICU census'); });
    return () => { active = false; };
  }, []);

  return (
    <main className="p-6 max-w-4xl mx-auto">
      <h1 className="text-2xl font-semibold mb-4">ICU Administration & Census</h1>
      {error && <div role="alert" className="p-3 mb-4 bg-red-50 text-red-700 rounded text-sm">{error}</div>}
      {census && (
        <div className="p-4 border rounded">
          <div className="text-sm">Total ICU Beds: <strong>{census.totalBeds}</strong></div>
          <div className="text-xs text-gray-500">Data Status: {census.dataStatus}</div>
        </div>
      )}
    </main>
  );
}
