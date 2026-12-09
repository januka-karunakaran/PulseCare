"use client";

export default function HrEmployeesPage() {
  return (
    <main className="p-6 max-w-5xl mx-auto space-y-4">
      <h1 className="text-2xl font-semibold">Employee &amp; Contract Management</h1>
      <p className="text-sm text-gray-600">
        Manage employee masters, active contracts, lifecycle transitions, and NOT_VERIFIED qualification gates.
      </p>
      <p className="text-sm text-amber-800 bg-amber-50 p-3 rounded">
        Confidential HR Document Storage: NOT_CONFIGURED (fail-closed).
      </p>
    </main>
  );
}
