"use client";

import { useCallback, useEffect, useState } from "react";
import Link from "next/link";
import ProtectedRoute from "@/app/components/ProtectedRoute";
import Sidebar from "@/app/components/Sidebar";
import Topbar from "@/app/components/Topbar";
import { supplyChainService } from "@/services/supplyChainService";
import { FaTruck, FaFileSignature, FaClipboardCheck, FaSync } from "react-icons/fa";

export default function SupplyChainProcurementPage() {
  const [suppliers, setSuppliers] = useState([]);
  const [requisitions, setRequisitions] = useState([]);
  const [purchaseOrders, setPurchaseOrders] = useState([]);
  const [receipts, setReceipts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  const loadAll = useCallback(async () => {
    try {
      setLoading(true);
      setError("");
      const [sup, reqs, pos, grns] = await Promise.all([
        supplyChainService.listSuppliers(),
        supplyChainService.listRequisitions(),
        supplyChainService.listPurchaseOrders(),
        supplyChainService.listGoodsReceipts(),
      ]);
      setSuppliers(Array.isArray(sup) ? sup : []);
      setRequisitions(Array.isArray(reqs) ? reqs : []);
      setPurchaseOrders(Array.isArray(pos) ? pos : []);
      setReceipts(Array.isArray(grns) ? grns : []);
    } catch (err) {
      setError(err.message || "Failed to load procurement data");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadAll();
  }, [loadAll]);

  const handleApproveReq = async (id) => {
    try {
      setError("");
      setNotice("");
      await supplyChainService.approveRequisition(id, "Approved via Procurement UI");
      setNotice("Requisition approved.");
      loadAll();
    } catch (err) {
      setError(err.message || "Unable to approve requisition");
    }
  };

  return (
    <ProtectedRoute allowedRoles={["ADMIN", "PHARMACIST"]}>
      <div className="app-layout">
        <Sidebar />
        <main className="app-main">
          <Topbar />
          <div className="page-content space-y-6">
            <div className="page-header flex flex-wrap items-center justify-between gap-3">
              <div>
                <h1>Procurement &amp; Supplier Operations</h1>
                <p>Supplier directory, purchase requisitions, POs, and goods receiving</p>
              </div>
              <div className="flex gap-2">
                <Link href="/supply-chain" className="btn btn-secondary btn-sm">Back to Inventory</Link>
                <button type="button" onClick={loadAll} className="btn btn-primary btn-sm">
                  <FaSync aria-hidden="true" /> Refresh
                </button>
              </div>
            </div>

            {error && <div role="alert" className="badge-red p-3 rounded-lg text-sm">{error}</div>}
            {notice && <div role="status" className="badge-green p-3 rounded-lg text-sm">{notice}</div>}

            {loading ? (
              <p className="text-sm text-slate-400">Loading procurement workflows...</p>
            ) : (
              <div className="grid-2">
                <section className="card space-y-3">
                  <h2 className="text-base font-bold flex items-center gap-2"><FaTruck aria-hidden="true" /> Suppliers ({suppliers.length})</h2>
                  {suppliers.length === 0 ? (
                    <p className="text-sm text-slate-400">No suppliers registered.</p>
                  ) : (
                    <ul className="space-y-2 text-sm">
                      {suppliers.map((s) => (
                        <li key={s.id} className="flex justify-between p-2 rounded bg-slate-800/40">
                          <span><strong>{s.name}</strong> ({s.supplierCode})</span>
                          <span className="badge badge-green">{s.status}</span>
                        </li>
                      ))}
                    </ul>
                  )}
                </section>

                <section className="card space-y-3">
                  <h2 className="text-base font-bold flex items-center gap-2"><FaFileSignature aria-hidden="true" /> Purchase Requisitions ({requisitions.length})</h2>
                  {requisitions.length === 0 ? (
                    <p className="text-sm text-slate-400">No requisitions submitted.</p>
                  ) : (
                    <ul className="space-y-2 text-sm">
                      {requisitions.map((r) => (
                        <li key={r.id} className="flex items-center justify-between gap-2 p-2 rounded bg-slate-800/40">
                          <div>
                            <div className="font-semibold">{r.requisitionNumber} — {r.requestingDepartment}</div>
                            <div className="text-xs text-slate-400">Est: LKR {r.totalEstimatedCostLkr}</div>
                          </div>
                          <div className="flex items-center gap-2">
                            <span className="badge badge-blue">{r.status}</span>
                            {r.status === "SUBMITTED" && (
                              <button type="button" onClick={() => handleApproveReq(r.id)} className="btn btn-primary btn-sm">
                                Approve
                              </button>
                            )}
                          </div>
                        </li>
                      ))}
                    </ul>
                  )}
                </section>

                <section className="card space-y-3">
                  <h2 className="text-base font-bold">Purchase Orders ({purchaseOrders.length})</h2>
                  {purchaseOrders.length === 0 ? (
                    <p className="text-sm text-slate-400">No purchase orders created.</p>
                  ) : (
                    <ul className="space-y-2 text-sm">
                      {purchaseOrders.map((po) => (
                        <li key={po.id} className="flex justify-between p-2 rounded bg-slate-800/40">
                          <div>
                            <div className="font-semibold">{po.poNumber} — {po.supplierName || po.supplierId}</div>
                            <div className="text-xs text-slate-400">
                              Total: {po.currency} {po.grandTotalLkr} | Dispatch: {po.supplierDispatchStatus}
                            </div>
                          </div>
                          <span className="badge badge-blue">{po.status}</span>
                        </li>
                      ))}
                    </ul>
                  )}
                </section>

                <section className="card space-y-3">
                  <h2 className="text-base font-bold flex items-center gap-2"><FaClipboardCheck aria-hidden="true" /> Goods Receipts ({receipts.length})</h2>
                  {receipts.length === 0 ? (
                    <p className="text-sm text-slate-400">No goods receipts recorded.</p>
                  ) : (
                    <ul className="space-y-2 text-sm">
                      {receipts.map((g) => (
                        <li key={g.id} className="flex justify-between p-2 rounded bg-slate-800/40">
                          <div>
                            <div className="font-semibold">{g.receiptNumber} (PO: {g.poNumber})</div>
                            <div className="text-xs text-slate-400">Posted: {g.postedToStock ? "Yes" : "Pending"}</div>
                          </div>
                          <span className="badge badge-green">{g.status}</span>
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
