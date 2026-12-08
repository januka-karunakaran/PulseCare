'use client';

import { useEffect, useState } from 'react';
import { fetchFhirCapabilities } from '../../../services/ehrService';

export default function EhrAdminGovernancePage() {
  const [caps, setCaps] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchFhirCapabilities()
      .then((data) => setCaps(data))
      .catch((err) => setError(err.message));
  }, []);

  return (
    <main className="p-6 space-y-6">
      <h1 className="text-2xl font-bold">EHR Governance &amp; Interoperability Status</h1>
      <div className="p-3 bg-amber-50 border border-amber-300 rounded text-sm">
        Binary Storage &amp; Malware Scanner: <strong>NOT_CONFIGURED</strong> | External FHIR Exchange: <strong>NOT_CONFIGURED</strong>
      </div>
      {error && <p className="text-red-600">{error}</p>}
      {caps && (
        <section className="p-4 border rounded">
          <h2 className="font-semibold">FHIR R4 CapabilityStatement (v{caps.fhirVersion})</h2>
          <p>External Exchange: {caps.externalExchange}</p>
        </section>
      )}
    </main>
  );
}
