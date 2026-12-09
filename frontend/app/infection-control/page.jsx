"use client";

import { useState } from "react";
import { fetchIpcSurveillance } from "../../services/opsQualityService";

export default function InfectionControlWorkspacePage() {
  const [cases, setCases] = useState([]);
  const [error, setError] = useState(null);

  async function loadCases() {
    setError(null);
    try {
      const data = await fetchIpcSurveillance();
      setCases(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err?.message || "Unable to load surveillance cases");
    }
  }

  return (
    <main className="p-6 max-w-5xl mx-auto space-y-4">
      <h1 className="text-2xl font-semibold">Infection Prevention &amp; Control</h1>
      <p className="text-sm text-gray-600">
        Suspected and confirmed cases require authorized clinician review. Public health reporting: NOT_CONFIGURED.
      </p>
      <button onClick={loadCases} className="px-4 py-2 rounded bg-blue-600 text-white text-sm">
        Load Surveillance Cases
      </button>
      {error && <div className="p-3 rounded bg-red-50 text-red-800 text-sm">{error}</div>}
      <p className="text-sm text-gray-700">Loaded cases: {cases.length}</p>
    </main>
  );
}
