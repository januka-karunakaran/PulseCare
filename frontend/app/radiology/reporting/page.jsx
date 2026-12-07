'use client';

import { useState } from 'react';
import { fetchViewerSummary } from '../../../services/radiologyService';

export default function RadiologyReportingPage() {
  const [accessionNumber, setAccessionNumber] = useState('');
  const [viewerData, setViewerData] = useState(null);
  const [error, setError] = useState('');

  async function handleLookup(e) {
    e.preventDefault();
    setError('');
    setViewerData(null);
    try {
      const data = await fetchViewerSummary(accessionNumber);
      setViewerData(data);
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <main className="p-6 space-y-6">
      <h1 className="text-2xl font-bold">Radiologist Reporting &amp; Viewer</h1>
      <div className="p-3 bg-amber-50 border border-amber-300 rounded text-sm">
        Viewer Mode: <strong>METADATA_ONLY_NO_PACS</strong> — No PACS/DICOMweb pixel stream configured; clinical metadata only.
      </div>
      <form onSubmit={handleLookup} className="flex gap-2 max-w-md">
        <input className="flex-1 border p-2 rounded" placeholder="Accession Number" value={accessionNumber} onChange={(e) => setAccessionNumber(e.target.value)} required />
        <button type="submit" className="px-4 py-2 bg-blue-600 text-white rounded">Load Study</button>
      </form>
      {error && <p className="text-red-600">{error}</p>}
      {viewerData && (
        <pre className="p-4 border rounded bg-gray-50 text-xs overflow-auto">
          {JSON.stringify(viewerData, null, 2)}
        </pre>
      )}
    </main>
  );
}
