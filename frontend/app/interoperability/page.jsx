"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import ProtectedRoute from "@/app/components/ProtectedRoute";
import Sidebar from "@/app/components/Sidebar";
import Topbar from "@/app/components/Topbar";
import { getInteropMonitoringSummary, getInteropTransactions } from "@/services/interopService";
import { FaExchangeAlt, FaHospital, FaExclamationTriangle, FaCheckCircle } from "react-icons/fa";

export default function InteroperabilityDashboardPage() {
  const [summary, setSummary] = useState(null);
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const load = async () => {
      try {
        setLoading(true);
        const [s, txs] = await Promise.all([
          getInteropMonitoringSummary(),
          getInteropTransactions(),
        ]);
        setSummary(s || null);
        setTransactions(txs || []);
      } catch (err) {
        setError(err.message || "Failed to load interoperability summary");
      } finally {
        setLoading(false);
      }
    };
    load();
  }, []);

  return (
    <ProtectedRoute allowedRoles={["ADMIN", "DOCTOR", "LAB_TECH"]}>
      <div className="app-container">
        <Sidebar />
        <div className="main-content">
          <Topbar title="Healthcare Interoperability Platform" />
          <div className="content-area space-y-6">
            {error && <div className="p-3 rounded bg-red-50 text-red-700 border border-red-200 text-sm">{error}</div>}

            {loading ? (
              <p className="text-sm text-slate-500">Loading interoperability metrics...</p>
            ) : summary && (
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
                <div className="card p-4 border-l-4 border-blue-500 flex items-center justify-between">
                  <div>
                    <div className="text-xs font-bold uppercase text-slate-500">Organizations / Endpoints</div>
                    <div className="text-2xl font-bold mt-1">{summary.totalOrganizations} / {summary.totalEndpoints}</div>
                  </div>
                  <FaHospital className="text-2xl text-blue-500 opacity-60" />
                </div>
                <div className="card p-4 border-l-4 border-emerald-500 flex items-center justify-between">
                  <div>
                    <div className="text-xs font-bold uppercase text-slate-500">Processed / Exported</div>
                    <div className="text-2xl font-bold mt-1">{summary.processedTransactions}</div>
                  </div>
                  <FaCheckCircle className="text-2xl text-emerald-500 opacity-60" />
                </div>
                <div className="card p-4 border-l-4 border-red-500 flex items-center justify-between">
                  <div>
                    <div className="text-xs font-bold uppercase text-slate-500">Failed / Dead-Lettered</div>
                    <div className="text-2xl font-bold mt-1">{summary.failedOrRejectedTransactions} / {summary.activeDeadLetters}</div>
                  </div>
                  <FaExclamationTriangle className="text-2xl text-red-500 opacity-60" />
                </div>
                <div className="card p-4 border-l-4 border-amber-500">
                  <div className="text-xs font-bold uppercase text-slate-500">External Gateways</div>
                  <div className="text-xs mt-1">HL7 Transport: <strong>{summary.hl7GatewayStatus}</strong></div>
                  <div className="text-xs">Terminology: <strong>{summary.terminologyGatewayStatus}</strong></div>
                </div>
              </div>
            )}

            <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
              <Link href="/interoperability/organizations" className="card p-4 hover:border-blue-400 transition">
                <div className="font-bold text-sm">Organizations &amp; Endpoints</div>
                <div className="text-xs text-slate-500 mt-1">Register external hospitals, systems &amp; HTTPS endpoints</div>
              </Link>
              <Link href="/interoperability/fhir" className="card p-4 hover:border-blue-400 transition">
                <div className="font-bold text-sm">FHIR R4 Exchange &amp; Validation</div>
                <div className="text-xs text-slate-500 mt-1">Validate, import &amp; consent-gated export bundles</div>
              </Link>
              <Link href="/interoperability/mpi" className="card p-4 hover:border-blue-400 transition">
                <div className="font-bold text-sm">MPI &amp; Identity Review</div>
                <div className="text-xs text-slate-500 mt-1">Patient identifiers, candidate matches &amp; merge governance</div>
              </Link>
              <Link href="/interoperability/hl7-ops" className="card p-4 hover:border-blue-400 transition">
                <div className="font-bold text-sm">HL7, Retries &amp; Consent</div>
                <div className="text-xs text-slate-500 mt-1">HL7 v2 parser, dead-letters, consent &amp; audit logs</div>
              </Link>
            </div>

            <div className="card p-5 space-y-3">
              <h2 className="font-bold text-sm flex items-center gap-2">
                <FaExchangeAlt className="text-blue-600" /> Recent Integration Transactions
              </h2>
              {transactions.length === 0 ? (
                <p className="text-xs text-slate-500">No integration transactions recorded yet.</p>
              ) : (
                <div className="overflow-x-auto">
                  <table className="w-full text-xs">
                    <thead>
                      <tr className="border-b text-left text-slate-500">
                        <th className="py-2 pr-3">Correlation ID</th>
                        <th className="py-2 pr-3">Standard</th>
                        <th className="py-2 pr-3">Direction</th>
                        <th className="py-2 pr-3">Resource</th>
                        <th className="py-2 pr-3">Status</th>
                      </tr>
                    </thead>
                    <tbody>
                      {transactions.slice(0, 15).map((tx) => (
                        <tr key={tx.id} className="border-b border-slate-100 dark:border-slate-800">
                          <td className="py-2 pr-3 font-mono">{tx.correlationId}</td>
                          <td className="py-2 pr-3">{tx.standard}</td>
                          <td className="py-2 pr-3">{tx.direction}</td>
                          <td className="py-2 pr-3">{tx.resourceType}</td>
                          <td className="py-2 pr-3"><span className="badge badge-info">{tx.status}</span></td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </ProtectedRoute>
  );
}
