"use client";

export default function PortalTelemedicinePage() {
  return (
    <main className="p-6 max-w-4xl mx-auto space-y-6">
      <header>
        <h1 className="text-2xl font-semibold">Telemedicine Waiting Room &amp; Consent</h1>
        <p className="text-sm text-red-700 font-medium">
          NOT for emergencies. Call local emergency services or visit the Emergency Department.
        </p>
      </header>

      <section className="border rounded p-4 bg-amber-50 text-amber-900 text-sm space-y-1">
        <p className="font-medium">Video Provider Status: NOT_CONFIGURED</p>
        <p>
          Live video join is disabled until an authorized telemedicine media provider is configured.
        </p>
      </section>
    </main>
  );
}
