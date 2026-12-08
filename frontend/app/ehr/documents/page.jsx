"use client";

export default function EhrDocumentsAndDisclosurePage() {
  return (
    <main className="p-6 max-w-4xl mx-auto space-y-6">
      <header>
        <h1 className="text-2xl font-semibold">EHR Documents &amp; Disclosure Control</h1>
        <p className="text-sm text-gray-600">
          Manage clinical document metadata, quarantine status, and consent-gated disclosures.
        </p>
      </header>

      <section className="border rounded p-4 bg-amber-50 text-amber-900 text-sm space-y-1">
        <p className="font-medium">Binary Storage &amp; Malware Scanner: NOT_CONFIGURED</p>
        <p>
          Uploads default to QUARANTINED and fail closed until an external malware scanner and
          private object storage adapter are configured.
        </p>
      </section>

      <section className="border rounded p-4 space-y-2">
        <h2 className="text-lg font-medium">Disclosure &amp; Release Safeguards</h2>
        <ul className="list-disc pl-5 text-sm text-gray-700 space-y-1">
          <li>All external disclosures require an active, unrevoked consent directive.</li>
          <li>Legal hold documents are protected from retention purge.</li>
          <li>Every retrieval and release action is recorded in the privacy audit log.</li>
        </ul>
      </section>
    </main>
  );
}
