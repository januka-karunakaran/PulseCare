"use client";

export default function PortalAppointmentsPage() {
  return (
    <main className="p-6 max-w-4xl mx-auto space-y-6">
      <header>
        <h1 className="text-2xl font-semibold">Portal Appointments &amp; Pre-Visit Intake</h1>
        <p className="text-sm text-gray-600">
          All appointment times are displayed in Asia/Colombo local time.
        </p>
      </header>

      <section className="border rounded p-4 space-y-2 text-sm">
        <p>Self-service booking uses idempotent slot reservation to prevent double booking.</p>
        <p>Pre-visit intake responses are marked PATIENT_REPORTED_UNVERIFIED until staff review.</p>
      </section>
    </main>
  );
}
