"use client";

import { useCallback, useEffect, useState } from "react";
import Link from "next/link";
import ProtectedRoute from "@/app/components/ProtectedRoute";
import Sidebar from "@/app/components/Sidebar";
import Topbar from "@/app/components/Topbar";
import { supplyChainService } from "@/services/supplyChainService";
import { FaDownload, FaChartBar, FaSync } from "react-icons/fa";

function escapeCsvCell(value) {
  const str = String(value ?? "");
  const formulaSafe = /^[=+\-@\t\r]/.test(str) ? `'${str}` : str;
  return `"${formulaSafe.replace(/"/g, '""')}"`;
}

export default function SupplyChainReportsPage() {
  const [valuation, setValuation] = useState([]);
  const [procurement, setProcurement] = useState(null);
  const [expiring, setExpiring] = useState([]);
  const [alerts, setAlerts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadReports = useCallback(async () => {
    try {
      setLoading(true);
      setError("");
      const [valData, procData, expData, alertData] = await Promise.all([
        supplyChainService.listValuationSnapshots(),
        supplyChainService.getProcurementReport(),
        supplyChainService.listExpiringBatches(60),
        supplyChainService.listLowStockAlerts(),
      ]);
      setValuation(Array.isArray(valData) ? valData : []);
      setProcurement(procData || null);
      setExpiring(Array.isArray(expData) ? expData : []);
      setAlerts(Array.isArray(alertData) ? alertData : []);
    } catch (err) {
      setError(err.message || "Failed to load supply chain reports");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadReports();
  }, [loadReports]);

  const exportExpiringCsv = () => {
    const header = ["SKU", "BatchNumber", "LocationId", "RemainingQty", "ExpiryDate", "Status"];
    const rows = expiring.map((b) => [
      b.sku || b.itemId,
      b.batchNumber,
      b.locationId,
      b.remainingQuantity,
      b.expiryDate,
      b.status,
    ]);
    const csv = [header, ...rows].map((row) => row.map(escapeCsvCell).join(",")).join("\n");
    const blob = new Blob([csv], { type: "text/csv;charset=utf-8;" });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = "pulsecare-near-expiry-report.csv";
    link.click();
    URL.revokeObjectURL(url);
  };

  return (
    <ProtectedRoute allowedRoles={["ADMIN", "PHARMACIST", "BILLING_STAFF"]}>
      <div className="app-layout">
        <Sidebar />
        <main className="app-main">
          <Topbar />
          <div className="page-content space-y-6">
            <div className="page-header flex flex-wrap items-center justify-between gap-3">
              <div>
                <h1>Inventory Reports, Valuation &amp; Export</h1>
                <p>Operational valuation, procurement KPIs, expiry risk, and CSV export</p>
              </div>
              <div className="flex flex-wrap gap-2">
                <Link href="/supply-chain" className="btn btn-secondary btn-sm">Back to Inventory</Link>
                <button type="button" onClick={exportExpiringCsv} className="btn btn-secondary btn-sm">
                  <FaDownload aria-hidden="true" /> Export Near-Expiry CSV
                </button>
                <button type="button" onClick={loadReports} className="btn btn-primary btn-sm">
                  <FaSync aria-hidden="true" /> Refresh
                </button>
              </div>
            </div>

            {error && <div role="alert" className="badge-red p-3 rounded-lg text-sm">{error}</div>}

            {loading ? (
              <p className="text-sm text-slate-400">Loading reports...</p>
            ) : (
              <div className="grid-2">
                <section className="card space-y-3">
                  <h2 className="text-base font-bold flex items-center gap-2"><FaChartBar aria-hidden="true" /> Procurement Performance</h2>
                  {procurement ? (
                    <div className="space-y-1 text-sm">
                      <p>Total POs: <strong>{procurement.totalPurchaseOrders}</strong></p>
                      <p>Partial Deliveries: <strong>{procurement.partialDeliveryCount}</strong> | Full: <strong>{procurement.fullDeliveryCount}</strong></p>
                      <p>Rejection Rate: <strong>{procurement.rejectionRatePercent !== null ? `${procurement.rejectionRatePercent}%` : "N/A (No receipts)"}</strong></p>
                      <p>Avg Cycle Time: <strong>{procurement.averageCycleHours !== null ? `${procurement.averageCycleHours.toFixed(1)} hrs` : "N/A"}</strong></p>
                    </div>
                  ) : (
                    <p className="text-sm text-slate-400">No procurement report data available.</p>
                  )}
                </section>

                <section className="card space-y-3">
                  <h2 className="text-base font-bold">Operational Valuation Snapshots ({valuation.length})</h2>
                  <p className="text-xs text-amber-400">Operational inventory valuation only — not an audited statutory financial statement.</p>
                  {valuation.length === 0 ? (
                    <p className="text-sm text-slate-400">No valuation snapshots captured yet.</p>
                  ) : (
                    <ul className="space-y-2 text-sm">
                      {valuation.slice(0, 5).map((v) => (
                        <li key={v.id} className="flex justify-between p-2 rounded bg-slate-800/40">
                          <span>{v.locationId} ({v.valuationMethod})</span>
                          <strong>LKR {v.totalValuationLkr}</strong>
                        </li>
                      ))}
                    </ul>
                  )}
                </section>

                <section className="card space-y-3">
                  <h2 className="text-base font-bold">Near-Expiry Batches (60 Days: {expiring.length})</h2>
                  {expiring.length === 0 ? (
                    <p className="text-sm text-slate-400">No batches expiring within 60 days.</p>
                  ) : (
                    <ul className="space-y-2 text-xs">
                      {expiring.slice(0, 10).map((b) => (
                        <li key={b.id} className="flex justify-between p-2 rounded bg-slate-800/40">
                          <span className="font-mono">{b.batchNumber} ({b.sku || b.itemId})</span>
                          <span>Exp: {b.expiryDate} | Qty: {b.remainingQuantity}</span>
                        </li>
                      ))}
                    </ul>
                  )}
                </section>

                <section className="card space-y-3">
                  <h2 className="text-base font-bold">Low-Stock Alerts ({alerts.length})</h2>
                  {alerts.length === 0 ? (
                    <p className="text-sm text-slate-400">No low-stock alerts.</p>
                  ) : (
                    <ul className="space-y-2 text-xs">
                      {alerts.slice(0, 10).map((a) => (
                        <li key={a.id} className="flex justify-between p-2 rounded bg-slate-800/40">
                          <span>{a.sku || a.itemId} ({a.locationId})</span>
                          <span className="badge badge-yellow">{a.alertStatus}: {a.availableQuantity} / {a.reorderLevel}</span>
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
