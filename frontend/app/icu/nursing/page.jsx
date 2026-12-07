'use client';

export default function IcuNursingPage() {
  return (
    <main className="p-6 max-w-4xl mx-auto">
      <h1 className="text-2xl font-semibold mb-2">ICU Nursing Flowsheet & Shift Handoff</h1>
      <p className="text-xs text-amber-700 bg-amber-50 p-2 rounded mb-4">
        Telemetry Notice: Bedside observations are MANUAL_NOT_LIVE unless a verified device gateway is connected.
      </p>
      <p className="text-sm text-gray-600">
        Use this workspace for nursing tasks, safety checklist attestations, and SBAR shift handoffs.
      </p>
    </main>
  );
}
