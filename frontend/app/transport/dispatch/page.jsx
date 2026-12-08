'use client';

import { useEffect, useState } from 'react';
import { fetchDispatchQueue } from '../../../services/transportService';

export default function DispatcherConsolePage() {
  const [queue, setQueue] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchDispatchQueue()
      .then((data) => setQueue(data || []))
      .catch((err) => setError(err.message));
  }, []);

  return (
    <main className="p-6 space-y-6">
      <h1 className="text-2xl font-bold">Dispatcher Operations Console</h1>
      <div className="p-3 bg-amber-50 border border-amber-300 rounded text-sm">
        Location Source: <strong>MANUAL / LAST REPORTED (MANUAL_NOT_LIVE)</strong> — Human dispatch approval required.
      </div>
      {error && <p className="text-red-600">{error}</p>}
      <section className="p-4 border rounded">
        <h2 className="font-semibold">Pending Transport Queue ({queue.length})</h2>
        <ul className="list-disc pl-5">
          {queue.map((q) => (
            <li key={q.id}>{q.requestNumber} - {q.category} ({q.requestedPriority})</li>
          ))}
        </ul>
      </section>
    </main>
  );
}
