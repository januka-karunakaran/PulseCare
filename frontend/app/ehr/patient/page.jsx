"use client";

export default function EhrPatientPortalPage() {
  return (
    <main className="p-6 max-w-4xl mx-auto space-y-6">
      <header>
        <h1 className="text-2xl font-semibold">Patient EHR Summary &amp; Consent Portal</h1>
        <p className="text-sm text-gray-600">
          View released clinical summaries, consent directives, and interoperability status.
        </p>
      </header>

      <section className="border rounded p-4 space-y-2">
        <h2 className="text-lg font-medium">Released Record &amp; Consent Notice</h2>
        <p className="text-sm text-gray-700">
          Only formally released summaries and signed clinical documents are visible here.
          External health information exchange is currently <span className="font-mono">NOT_CONFIGURED</span>
          and fails closed until an authorized exchange endpoint is enabled.
        </p>
      </section>
    </main>
  );
}
