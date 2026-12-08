'use client';

export default function PreauthWorkbenchPage() {
  return (
    <main className="p-6 space-y-6">
      <h1 className="text-2xl font-bold">Prior Authorization Workbench</h1>
      <div className="p-3 bg-amber-50 border border-amber-300 rounded text-sm">
        Approvals require documented external payer decision evidence (APPROVED_BY_PAYER).
      </div>
      <section className="p-4 border rounded">
        <p className="text-sm text-gray-700">
          Track prior authorization requests, document completeness, and payer decision provenance.
        </p>
      </section>
    </main>
  );
}
