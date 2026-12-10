"use client";

import { useState } from "react";
import { fetchSystemReadiness } from "../../../services/readinessService";

export default function AdminReadinessPage() {
  const [status, setStatus] = useState(null);
  const [error, setError] = useState(null);

  async function load() {
    setError(null);
    try {
      setStatus(await fetchSystemReadiness());
    } catch (err) {
      setError(err?.message || "Unable to load readiness");
    }
  }

  return (
    <main className="p-6 max-w-4xl mx-auto space-y-4">
      <h1 className="text-2xl font-semibold">System Release Readiness</h1>
      <button onClick={load} className="px-4 py-2 rounded bg-blue-600 text-white text-sm">
        Check Readiness
      </button>
      {error && <div className="p-3 rounded bg-red-50 text-red-800 text-sm">{error}</div>}
      {status && <pre className="p-3 rounded bg-gray-100 text-xs">{JSON.stringify(status, null, 2)}</pre>}
    </main>
  );
}
