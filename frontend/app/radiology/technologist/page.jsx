'use client';

import { useEffect, useState } from 'react';
import { fetchTechnologistWorklist } from '../../../services/radiologyService';

export default function RadiologyTechnologistPage() {
  const [worklist, setWorklist] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchTechnologistWorklist()
      .then((data) => setWorklist(data || []))
      .catch((err) => setError(err.message));
  }, []);

  return (
    <main className="p-6 space-y-6">
      <h1 className="text-2xl font-bold">Technologist Imaging Worklist</h1>
      {error && <p className="text-red-600">{error}</p>}
      <section className="p-4 border rounded">
        <h2 className="font-semibold">Performed / Active Exams ({worklist.length})</h2>
        <ul className="list-disc pl-5">
          {worklist.map((item) => (
            <li key={item.id}>{item.accessionNumber} - {item.status}</li>
          ))}
        </ul>
      </section>
    </main>
  );
}
