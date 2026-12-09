"use client";

export default function PortalRecordsResultsBillingPage() {
  return (
    <main className="p-6 max-w-4xl mx-auto space-y-6">
      <header>
        <h1 className="text-2xl font-semibold">Released Records, Results &amp; Billing</h1>
        <p className="text-sm text-gray-600">
          Only clinician-signed, formally released records and authoritative LKR invoice summaries are shown.
        </p>
      </header>

      <section className="border rounded p-4 space-y-2 text-sm">
        <p>Radiology Imaging Mode: <span className="font-mono">METADATA_ONLY_NO_PACS</span></p>
        <p>Online Payment Gateway: <span className="font-mono">NOT_CONFIGURED</span></p>
      </section>
    </main>
  );
}
