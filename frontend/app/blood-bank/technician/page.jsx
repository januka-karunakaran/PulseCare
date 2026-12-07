'use client';

import { useState } from 'react';
import { lookupBloodUnit } from '../../../services/bloodBankService';

export default function BloodBankTechnicianPage() {
  const [barcode, setBarcode] = useState('');
  const [unit, setUnit] = useState(null);
  const [error, setError] = useState('');

  async function handleLookup(e) {
    e.preventDefault();
    setError('');
    setUnit(null);
    try {
      const data = await lookupBloodUnit(barcode);
      setUnit(data);
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <main className="p-6 space-y-6">
      <h1 className="text-2xl font-bold">Blood Bank Technician &amp; Lab Worklist</h1>
      <div className="p-3 bg-amber-50 border border-amber-300 rounded text-sm">
        Safety Notice: Human-verified immunohematology and crossmatch attestation required before issue. No automated compatibility inference.
      </div>
      <form onSubmit={handleLookup} className="flex gap-2 max-w-md">
        <input className="flex-1 border p-2 rounded" placeholder="Unit Barcode" value={barcode} onChange={(e) => setBarcode(e.target.value)} required />
        <button type="submit" className="px-4 py-2 bg-blue-600 text-white rounded">Lookup Unit</button>
      </form>
      {error && <p className="text-red-600">{error}</p>}
      {unit && (
        <pre className="p-4 border rounded bg-gray-50 text-xs overflow-auto">
          {JSON.stringify(unit, null, 2)}
        </pre>
      )}
    </main>
  );
}
