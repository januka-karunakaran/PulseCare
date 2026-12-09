"use client";

export default function PortalMessagesNotificationsPage() {
  return (
    <main className="p-6 max-w-4xl mx-auto space-y-6">
      <header>
        <h1 className="text-2xl font-semibold">Secure Messages &amp; Notification Preferences</h1>
        <p className="text-sm text-gray-600">
          Communicate with your care team through authenticated, facility-scoped threads.
        </p>
      </header>

      <section className="border rounded p-4 space-y-2 text-sm">
        <p>Attachment Storage &amp; Scanner: <span className="font-mono">NOT_CONFIGURED</span> (fail-closed)</p>
        <p>Outbound SMS/Email Channels: <span className="font-mono">NOT_CONFIGURED</span> (fail-closed)</p>
      </section>
    </main>
  );
}
