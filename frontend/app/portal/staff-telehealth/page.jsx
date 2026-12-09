"use client";

export default function StaffTelehealthOperationsPage() {
  return (
    <main className="p-6 max-w-4xl mx-auto space-y-6">
      <header>
        <h1 className="text-2xl font-semibold">Clinician &amp; Staff Telehealth Operations</h1>
        <p className="text-sm text-gray-600">
          Manage verified clinician sessions, waiting room admission, and facility-scoped inbox routing.
        </p>
      </header>

      <section className="border rounded p-4 space-y-2 text-sm">
        <p>Clinician credentials default to NOT_VERIFIED until administrator review.</p>
        <p>Admission requires active informed consent and verified patient portal linking.</p>
      </section>
    </main>
  );
}
