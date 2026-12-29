"use client";

import { useCallback, useEffect, useState } from "react";
import Link from "next/link";
import ProtectedRoute from "@/app/components/ProtectedRoute";
import Sidebar from "@/app/components/Sidebar";
import Topbar from "@/app/components/Topbar";
import { supplyChainService } from "@/services/supplyChainService";
import {
  FaBoxes,
  FaWarehouse,
  FaExclamationTriangle,
  FaClock,
  FaHistory,
  FaSearch,
  FaSync,
} from "react-icons/fa";

export default function SupplyChainInventoryPage() {
  const [summary, setSummary] = useState(null);
  const [items, setItems] = useState([]);
  const [locations, setLocations] = useState([]);
  const [selectedLocation, setSelectedLocation] = useState("");
  const [balances, setBalances] = useState([]);
  const [movements, setMovements] = useState([]);
  const [query, setQuery] = useState("");
  const [classification, setClassification] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadData = useCallback(async () => {
    try {
      setLoading(true);
      setError("");
      const [sumData, itemData, locData, ledData] = await Promise.all([
        supplyChainService.getAnalyticsSummary(),
        supplyChainService.listItems({ query, classification }),
        supplyChainService.listLocations(),
        supplyChainService.listLedger(),
      ]);
      setSummary(sumData);
      setItems(Array.isArray(itemData) ? itemData : []);
      const locs = Array.isArray(locData) ? locData : [];
      setLocations(locs);
      setMovements(Array.isArray(ledData) ? ledData.slice(0, 15) : []);
      if (locs.length > 0 && !selectedLocation) {
        setSelectedLocation(locs[0].id);
      }
    } catch (err) {
      setError(err.message || "Failed to load supply chain inventory");
    } finally {
      setLoading(false);
    }
  }, [query, classification, selectedLocation]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  useEffect(() => {
    if (!selectedLocation) return;
    supplyChainService
      .getBalancesByLocation(selectedLocation)
      .then((res) => setBalances(Array.isArray(res) ? res : []))
      .catch(() => setBalances([]));
  }, [selectedLocation]);

  return (
    <ProtectedRoute allowedRoles={["ADMIN", "PHARMACIST", "LAB_TECH"]}>
      <div className="app-layout">
        <Sidebar />
        <main className="app-main">
          <Topbar />
          <div className="page-content space-y-6">
            <div className="page-header flex flex-wrap items-center justify-between gap-3">
              <div>
                <h1>Hospital Inventory &amp; Supply Chain</h1>
                <p>Central stores, department stock balances, batches, and immutable ledger</p>
              </div>
              <div className="flex flex-wrap gap-2">
                <Link href="/supply-chain/procurement" className="btn btn-secondary btn-sm">
                  Procurement &amp; Suppliers
                </Link>
                <Link href="/supply-chain/warehouse" className="btn btn-secondary btn-sm">
                  Warehouse Ops
                </Link>
                <Link href="/supply-chain/reports" className="btn btn-secondary btn-sm">
                  Reports &amp; Valuation
                </Link>
                <button type="button" onClick={loadData} className="btn btn-primary btn-sm">
                  <FaSync aria-hidden="true" /> Refresh
                </button>
              </div>
            </div>

            {error && (
              <div role="alert" className="badge-red p-3 rounded-lg text-sm">
                {error}
              </div>
            )}

            {/* KPIs */}
            <div className="grid-4">
              <div className="kpi-card" style={{ "--kpi-color": "var(--blue)" }}>
                <div className="kpi-value">{summary?.totalActiveCatalogueItems ?? 0}</div>
                <div className="kpi-label flex items-center gap-1"><FaBoxes aria-hidden="true" /> Active Items</div>
              </div>
              <div className="kpi-card" style={{ "--kpi-color": "var(--cyan)" }}>
                <div className="kpi-value">{summary?.totalLocations ?? 0}</div>
                <div className="kpi-label flex items-center gap-1"><FaWarehouse aria-hidden="true" /> Store Locations</div>
              </div>
              <div className="kpi-card" style={{ "--kpi-color": "var(--amber)" }}>
                <div className="kpi-value">{summary?.lowStockCount ?? 0}</div>
                <div className="kpi-label flex items-center gap-1"><FaExclamationTriangle aria-hidden="true" /> Low Stock</div>
              </div>
              <div className="kpi-card" style={{ "--kpi-color": "var(--rose)" }}>
                <div className="kpi-value">{summary?.nearExpiryBatchCount ?? 0}</div>
                <div className="kpi-label flex items-center gap-1"><FaClock aria-hidden="true" /> Near-Expiry Batches</div>
              </div>
            </div>

            {/* Catalogue Filter & Table */}
            <section className="card space-y-4">
              <div className="flex flex-wrap items-center justify-between gap-3">
                <h2 className="text-base font-bold">Item Catalogue</h2>
                <div className="flex flex-wrap gap-2">
                  <div className="search-bar">
                    <FaSearch aria-hidden="true" />
                    <input
                      aria-label="Search inventory catalogue"
                      placeholder="Search SKU or name..."
                      value={query}
                      onChange={(e) => setQuery(e.target.value)}
                    />
                  </div>
                  <select
                    aria-label="Filter by classification"
                    value={classification}
                    onChange={(e) => setClassification(e.target.value)}
                    className="btn btn-secondary btn-sm"
                  >
                    <option value="">All Classifications</option>
                    <option value="MEDICINE">Medicine</option>
                    <option value="LAB_CONSUMABLE">Lab Consumable</option>
                    <option value="EQUIPMENT_CONSUMABLE">Equipment Consumable</option>
                    <option value="SURGICAL_SUPPLY">Surgical Supply</option>
                    <option value="GENERAL_SUPPLY">General Supply</option>
                  </select>
                </div>
              </div>

              {loading ? (
                <p className="text-sm text-slate-400">Loading catalogue...</p>
              ) : items.length === 0 ? (
                <p className="text-sm text-slate-400">No inventory items found matching current filters.</p>
              ) : (
                <div className="overflow-x-auto">
                  <table className="w-full text-sm text-left">
                    <thead>
                      <tr className="border-b border-slate-700 text-xs uppercase text-slate-400">
                        <th className="py-2 pr-3">SKU</th>
                        <th className="py-2 pr-3">Name</th>
                        <th className="py-2 pr-3">Classification</th>
                        <th className="py-2 pr-3">Unit</th>
                        <th className="py-2 pr-3">Status</th>
                      </tr>
                    </thead>
                    <tbody>
                      {items.map((item) => (
                        <tr key={item.id} className="border-b border-slate-800/60">
                          <td className="py-2 pr-3 font-mono text-xs">{item.sku}</td>
                          <td className="py-2 pr-3 font-medium">{item.name}</td>
                          <td className="py-2 pr-3"><span className="badge badge-blue">{item.classification}</span></td>
                          <td className="py-2 pr-3">{item.baseUnitCode}</td>
                          <td className="py-2 pr-3"><span className="badge badge-green">{item.status}</span></td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </section>

            {/* Stock Balances by Location + Movement Ledger */}
            <div className="grid-2">
              <section className="card space-y-3">
                <div className="flex items-center justify-between gap-2">
                  <h2 className="text-base font-bold">Stock Balances by Location</h2>
                  <select
                    aria-label="Select storage location"
                    value={selectedLocation}
                    onChange={(e) => setSelectedLocation(e.target.value)}
                    className="btn btn-secondary btn-sm"
                  >
                    {locations.length === 0 && <option value="">No locations</option>}
                    {locations.map((loc) => (
                      <option key={loc.id} value={loc.id}>{loc.name} ({loc.code})</option>
                    ))}
                  </select>
                </div>
                {balances.length === 0 ? (
                  <p className="text-sm text-slate-400">No stock balances recorded for this location.</p>
                ) : (
                  <ul className="space-y-2 text-sm">
                    {balances.map((b) => (
                      <li key={b.id} className="flex items-center justify-between p-2 rounded bg-slate-800/40">
                        <span className="font-mono text-xs">{b.sku || b.itemId}</span>
                        <span>On Hand: <strong>{b.onHandQuantity}</strong> | Avail: <strong>{b.availableQuantity}</strong></span>
                        <span className="badge badge-blue">{b.stockStatus}</span>
                      </li>
                    ))}
                  </ul>
                )}
              </section>

              <section className="card space-y-3">
                <h2 className="text-base font-bold flex items-center gap-2"><FaHistory aria-hidden="true" /> Recent Stock Movements</h2>
                {movements.length === 0 ? (
                  <p className="text-sm text-slate-400">No movements recorded yet.</p>
                ) : (
                  <ul className="space-y-2 text-xs">
                    {movements.map((m) => (
                      <li key={m.id} className="flex items-center justify-between p-2 rounded bg-slate-800/40">
                        <span className="font-mono">{m.movementType}</span>
                        <span>{m.sku || m.itemId} ({m.quantity})</span>
                        <span className="text-slate-400">Avail: {m.availableAfter}</span>
                      </li>
                    ))}
                  </ul>
                )}
              </section>
            </div>
          </div>
        </main>
      </div>
    </ProtectedRoute>
  );
}
