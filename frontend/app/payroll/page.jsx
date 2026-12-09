"use client";

export default function PayrollAdministrationPage() {
  return (
    <main className="p-6 max-w-5xl mx-auto space-y-4">
      <h1 className="text-2xl font-semibold">Payroll Administration</h1>
      <p className="text-sm text-gray-600">
        LKR BigDecimal payroll runs with maker-checker approval and FINALIZED_LOCKED immutability.
      </p>
      <div className="p-3 rounded bg-amber-50 text-amber-900 text-sm space-y-1">
        <p>Statutory Policy (EPF/ETF/APIT): NOT_CONFIGURED until verified &amp; approved.</p>
        <p>Automated Bank Disbursement: NOT_CONFIGURED (fail-closed).</p>
      </div>
    </main>
  );
}
