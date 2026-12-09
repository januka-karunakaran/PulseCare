"use client";

import { useState } from "react";
import { fetchPortalDashboard } from "../../services/portalService";

export default function PatientPortalDashboardPage() {
  const [patientId, setPatientId] = useState("");
  const [dashboard, setDashboard] = useState(null);
  const [error, setError] = useState(null);

  async function handleLoad(e) {
    e.preventDefault();
    setError(null);
    try {
      const data = await fetchPortalDashboard(patientId);
      setDashboard(data);
    } catch (err) {
      setError(err?.message || "Unable to load portal dashboard");
    }
  }

  return (
    <main className="p-6 max-w-4xl mx-auto space-y-6">
      <header>
        <h1 className="text-2xl font-semibold">PulseCare Patient Portal</h1>
        <p className="text-sm text-red-700 font-medium">
          This portal is NOT an emergency or instant-response service.
        </p>
      </header>

      <form onSubmit={handleLoad} className="flex gap-2">
        <input
          type="text"
          value={patientId}
          onChange={(e) => setPatientId(e.target.value)}
          required
          placeholder="Verified Patient ID"
          className="border rounded px-3 py-2 text-sm flex-1"
        />
        <button type="submit" className="px-4 py-2 rounded bg-blue-600 text-white text-sm">
          Load Summary
        </button>
      </form>

      {error && <div className="p-3 rounded bg-red-50 text-red-800 text-sm">{error}</div>}
      {dashboard && (
        <section className="border rounded p-4 space-y-2 text-sm">
          <p>Timezone: {dashboard.timezone}</p>
          <p>Outstanding Balance (LKR): {String(dashboard.outstandingBalanceLkr)}</p>
          <p>Video Provider: {dashboard.videoProviderStatus}</p>
          <p>Outbound Channels: {dashboard.outboundChannelStatus}</p>
        </section>
      )}
    </main>
  );
}
