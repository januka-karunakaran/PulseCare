'use client';

export default function CoverageEligibilityPage() {
  return (
    <main className="p-6 space-y-6">
      <h1 className="text-2xl font-bold">Patient Coverage &amp; Eligibility Verification</h1>
      <div className="p-3 bg-amber-50 border border-amber-300 rounded text-sm">
        Estimates are <strong>PROVISIONAL_NOT_GUARANTEED</strong>. Absence of verified payer proof remains <strong>UNKNOWN</strong> (never ELIGIBLE).
      </div>
      <section className="p-4 border rounded">
        <p className="text-sm text-gray-700">
          Select a patient encounter to review policy enrollment, coordination of benefits, and payer verification evidence.
        </p>
      </section>
    </main>
  );
}
