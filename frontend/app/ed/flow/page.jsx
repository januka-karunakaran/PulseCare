'use client';

import { useEffect, useState } from 'react';
import { edService } from '../../../services/edService';

export default function EdFlowPage() {
  const [items, setItems] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    edService.getQueue()
      .then((data) => { if (active) setItems(data?.content || []); })
      .catch((err) => { if (active) setError(err.message || 'Failed to load ED queue'); });
    return () => { active = false; };
  }, []);

  return (
    <main className="p-6 max-w-4xl mx-auto">
      <h1 className="text-2xl font-semibold mb-4">ED Patient Flow & Minimal-PHI Queue</h1>
      {error && <div role="alert" className="p-3 mb-4 bg-red-50 text-red-700 rounded text-sm">{error}</div>}
      <div className="space-y-2">
        {items.map((item) => (
          <div key={item.visitNumber} className="p-3 border rounded flex justify-between text-sm">
            <span className="font-medium">{item.visitNumber} ({item.siteId})</span>
            <span className="text-xs px-2 py-1 rounded bg-gray-100">{item.status}</span>
          </div>
        ))}
      </div>
    </main>
  );
}
