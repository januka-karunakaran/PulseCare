"use client";

import { useState } from "react";
import { fetchFacilityEmployees } from "../../services/hrFinanceService";

export default function HrWorkspacePage() {
  const [employees, setEmployees] = useState([]);
  const [error, setError] = useState(null);

  async function loadEmployees() {
    setError(null);
    try {
      const data = await fetchFacilityEmployees();
      setEmployees(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err?.message || "Unable to load HR workforce");
    }
  }

  return (
    <main className="p-6 max-w-5xl mx-auto space-y-6">
      <header>
        <h1 className="text-2xl font-semibold">HR &amp; Workforce Workspace</h1>
        <p className="text-sm text-gray-600">
          Facility-scoped employee directory, contracts, and lifecycle governance.
        </p>
      </header>
      <button onClick={loadEmployees} className="px-4 py-2 rounded bg-blue-600 text-white text-sm">
        Load Facility Workforce
      </button>
      {error && <div className="p-3 rounded bg-red-50 text-red-800 text-sm">{error}</div>}
      <p className="text-sm text-gray-700">Loaded records: {employees.length}</p>
    </main>
  );
}
