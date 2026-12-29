"use client";

import { useCallback, useEffect, useState } from "react";
import Link from "next/link";
import ProtectedRoute from "@/app/components/ProtectedRoute";
import Sidebar from "@/app/components/Sidebar";
import Topbar from "@/app/components/Topbar";
import { supplyChainService } from "@/services/supplyChainService";
import { FaExchangeAlt, FaSlidersH, FaClipboardList, FaShieldAlt, FaSync } from "react-icons/fa";

export default function SupplyChainWarehousePage() {
  const [transfers, setTransfers] = useState([]);
  const [adjustments, setAdjustments] = useState([]);
  const [counts, setCounts] = useState([]);
  const [quarantines, setQuarantines] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadAll = useCallback(async () => {
    try {
      setLoading(true);
      setError("");
      const [trf, adj, cnt, quar] = await Promise.all([
        supplyChainService.listTransfers(),
        supplyChainService.listAdjustments(),
        supplyChainService.listStockCounts(),
        supplyChainService.listQuarantine(),
      ]);
      setTransfers(Array.isArray(trf) ? trf : []);
      setAdjustments(Array.isArray(adj) ? adj : []);
      setCounts(Array.isArray(cnt) ? cnt : []);
      setQuarantines(Array.isArray(quar) ? quar : []);
    } catch (err) {
      setError(err.message || "Failed to load warehouse operations");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadAll();
  }, [loadAll]);

  return (
    <ProtectedRoute allowedRoles={["ADMIN", "PHARMACIST", "LAB_TECH"]}>
      <div className="app-layout">
        <Sidebar />
        <main className="app-main">
          <Topbar />
          <div className="page-content space-y-6">
            <div className="page-header flex flex-wrap items-center justify-between gap-3">
              <div>
                <h1>Warehouse &amp; Stock Operations</h1>
                <p>Inter-location transfers, cycle counts, controlled adjustments, and quarantine</p>
              </div>
              <div className="flex gap-2">
                <Link href="/supply-chain" className="btn btn-secondary btn-sm">Back to Inventory</Link>
                <button type="button" onClick={loadAll} className="btn btn-primary btn-sm">
                  <FaSync aria-hidden="true" /> Refresh
                </button>
              </div>
            </div>

            {error && <div role="alert" className="badge-red p-3 rounded-lg text-sm">{error}</div>}

            {loading ? (
              <p className="text-sm text-slate-400">Loading warehouse operations...</p>
            ) : (
              <div className="grid-2">
                <section className="card space-y-3">
                  <h2 className="text-base font-bold flex items-center gap-2"><FaExchangeAlt aria-hidden="true" /> Stock Transfers ({transfers.length})</h2>
                  {transfers.length === 0 ? (
                    <p className="text-sm text-slate-400">No inter-location transfers recorded.</p>
                  ) : (
                    <ul className="space-y-2 text-sm">
                      {transfers.map((t) => (
                        <li key={t.id} className="flex justify-between p-2 rounded bg-slate-800/40">
                          <span><strong>{t.transferNumber}</strong> ({t.sourceLocationId} &rarr; {t.destinationLocationId})</span>
                          <span className="badge badge-blue">{t.status}</span>
                        </li>
                      ))}
                    </ul>
                  )}
                </section>

                <section className="card space-y-3">
                  <h2 className="text-base font-bold flex items-center gap-2"><FaClipboardList aria-hidden="true" /> Stock Counts ({counts.length})</h2>
                  {counts.length === 0 ? (
                    <p className="text-sm text-slate-400">No stock count sessions recorded.</p>
                  ) : (
                    <ul className="space-y-2 text-sm">
                      {counts.map((c) => (
                        <li key={c.id} className="flex justify-between p-2 rounded bg-slate-800/40">
                          <span><strong>{c.countNumber}</strong> {c.blindCount ? "(Blind)" : ""}</span>
                          <span className="badge badge-green">{c.status}</span>
                        </li>
                      ))}
                    </ul>
                  )}
                </section>

                <section className="card space-y-3">
                  <h2 className="text-base font-bold flex items-center gap-2"><FaSlidersH aria-hidden="true" /> Adjustments &amp; Write-Offs ({adjustments.length})</h2>
                  {adjustments.length === 0 ? (
                    <p className="text-sm text-slate-400">No stock adjustments recorded.</p>
                  ) : (
                    <ul className="space-y-2 text-sm">
                      {adjustments.map((a) => (
                        <li key={a.id} className="flex justify-between p-2 rounded bg-slate-800/40">
                          <span><strong>{a.adjustmentNumber}</strong> — {a.adjustmentType} ({a.quantity})</span>
                          <span className="badge badge-yellow">{a.status}</span>
                        </li>
                      ))}
                    </ul>
                  )}
                </section>

                <section className="card space-y-3">
                  <h2 className="text-base font-bold flex items-center gap-2"><FaShieldAlt aria-hidden="true" /> Quarantine &amp; Recalls ({quarantines.length})</h2>
                  {quarantines.length === 0 ? (
                    <p className="text-sm text-slate-400">No quarantined or recalled batches.</p>
                  ) : (
                    <ul className="space-y-2 text-sm">
                      {quarantines.map((q) => (
                        <li key={q.id} className="flex justify-between p-2 rounded bg-slate-800/40">
                          <span><strong>{q.batchNumber}</strong> — {q.reasonType} ({q.quantity})</span>
                          <span className="badge badge-red">{q.status}</span>
                        </li>
                      ))}
                    </ul>
                  )}
                </section>
              </div>
            )}
          </div>
        </main>
      </div>
    </ProtectedRoute>
  );
}
