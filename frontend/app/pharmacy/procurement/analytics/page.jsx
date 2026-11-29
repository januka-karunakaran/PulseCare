"use client";

import { useState, useEffect } from "react";
import {
  getInventoryValuationSummary,
  getSupplierPerformance,
  getNearExpiryBatches,
} from "@/services/procurementService";

export default function ProcurementAnalyticsPage() {
  const [summary, setSummary] = useState(null);
  const [supplierMetrics, setSupplierMetrics] = useState([]);
  const [nearExpiry, setNearExpiry] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    async function loadData() {
      try {
        setLoading(true);
        const [sumRes, supRes, expRes] = await Promise.all([
          getInventoryValuationSummary(),
          getSupplierPerformance(),
          getNearExpiryBatches(90),
        ]);

        if (sumRes.success) setSummary(sumRes.data);
        if (supRes.success) setSupplierMetrics(supRes.data || []);
        if (expRes.success) setNearExpiry(expRes.data || []);
      } catch (err) {
        setError(err.message || "Failed to load procurement analytics");
      } finally {
        setLoading(false);
      }
    }
    loadData();
  }, []);

  const handleExportCsv = () => {
    window.open("/api/procurement/analytics/valuation/export-csv", "_blank");
  };

  if (loading) {
    return <div className="p-8 text-center text-gray-500">Loading procurement & valuation analytics...</div>;
  }

  return (
    <div className="p-6 space-y-6">
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Procurement & Inventory Analytics</h1>
          <p className="text-sm text-gray-500">Live valuation, near-expiry risk exposure, and supplier fulfillment metrics</p>
        </div>
        <button
          onClick={handleExportCsv}
          className="px-4 py-2 bg-emerald-600 text-white rounded-md hover:bg-emerald-700 transition font-medium text-sm flex items-center space-x-2"
        >
          <span>Export Valuation CSV</span>
        </button>
      </div>

      {error && <div className="p-4 bg-red-50 text-red-700 rounded-md">{error}</div>}

      {/* KPI Cards */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
        <div className="bg-white p-5 rounded-lg border border-gray-200 shadow-sm">
          <div className="text-xs uppercase font-semibold text-gray-500 tracking-wider">Total Inventory Valuation</div>
          <div className="text-2xl font-bold text-gray-900 mt-2 font-mono">
            LKR {Number(summary?.totalValuation || 0).toLocaleString("en-US", { minimumFractionDigits: 2 })}
          </div>
          <div className="text-xs text-gray-400 mt-1">{summary?.totalActiveBatches || 0} active batches</div>
        </div>

        <div className="bg-white p-5 rounded-lg border border-gray-200 shadow-sm">
          <div className="text-xs uppercase font-semibold text-red-500 tracking-wider">Near Expiry Exposure (&lt;90d)</div>
          <div className="text-2xl font-bold text-red-600 mt-2 font-mono">
            LKR {Number(summary?.nearExpiryValuation || 0).toLocaleString("en-US", { minimumFractionDigits: 2 })}
          </div>
          <div className="text-xs text-red-400 mt-1">{summary?.nearExpiryBatchesCount || 0} batches at risk</div>
        </div>

        <div className="bg-white p-5 rounded-lg border border-gray-200 shadow-sm">
          <div className="text-xs uppercase font-semibold text-gray-500 tracking-wider">Active Suppliers</div>
          <div className="text-2xl font-bold text-gray-900 mt-2">
            {supplierMetrics.length}
          </div>
          <div className="text-xs text-gray-400 mt-1">Monitored vendors</div>
        </div>

        <div className="bg-white p-5 rounded-lg border border-gray-200 shadow-sm">
          <div className="text-xs uppercase font-semibold text-gray-500 tracking-wider">Avg Supplier Fulfillment</div>
          <div className="text-2xl font-bold text-emerald-600 mt-2">
            {supplierMetrics.length > 0
              ? (
                  supplierMetrics.reduce((acc, m) => acc + (m.fulfillmentRatePercentage || 0), 0) /
                  supplierMetrics.length
                ).toFixed(1)
              : 0}%
          </div>
          <div className="text-xs text-gray-400 mt-1">Across all purchase orders</div>
        </div>
      </div>

      {/* Supplier Performance Table */}
      <div className="bg-white shadow rounded-lg overflow-hidden border border-gray-200">
        <div className="p-4 border-b border-gray-200 bg-gray-50">
          <h2 className="text-md font-bold text-gray-900">Supplier Fulfillment & Quality Scorecard</h2>
        </div>
        <table className="min-w-full divide-y divide-gray-200">
          <thead className="bg-gray-50">
            <tr>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Supplier</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Orders Placed</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Completed</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Fulfillment %</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Returns</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Recalls</th>
              <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">Total Spend</th>
            </tr>
          </thead>
          <tbody className="bg-white divide-y divide-gray-200">
            {supplierMetrics.map((sm) => (
              <tr key={sm.supplierId}>
                <td className="px-6 py-4 whitespace-nowrap text-sm font-semibold text-gray-900">{sm.supplierName}</td>
                <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-700">{sm.totalPurchaseOrders}</td>
                <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-700">{sm.completedPurchaseOrders}</td>
                <td className="px-6 py-4 whitespace-nowrap text-sm font-medium">
                  <span className={sm.fulfillmentRatePercentage >= 90 ? "text-green-600" : "text-amber-600"}>
                    {sm.fulfillmentRatePercentage}%
                  </span>
                </td>
                <td className="px-6 py-4 whitespace-nowrap text-sm text-red-600">{sm.returnIncidentsCount}</td>
                <td className="px-6 py-4 whitespace-nowrap text-sm text-red-600">{sm.recallIncidentsCount}</td>
                <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-mono text-gray-900">
                  LKR {Number(sm.totalSpend || 0).toLocaleString("en-US", { minimumFractionDigits: 2 })}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* Near Expiry Batches */}
      <div className="bg-white shadow rounded-lg overflow-hidden border border-gray-200">
        <div className="p-4 border-b border-gray-200 bg-red-50">
          <h2 className="text-md font-bold text-red-900">Urgent: Batches Expiring in Next 90 Days</h2>
        </div>
        <table className="min-w-full divide-y divide-gray-200">
          <thead className="bg-gray-50">
            <tr>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Batch Number</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Medicine</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Available Qty</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Unit Cost</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">At-Risk Value</th>
              <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">Expiry Date</th>
            </tr>
          </thead>
          <tbody className="bg-white divide-y divide-gray-200">
            {nearExpiry.length === 0 ? (
              <tr>
                <td colSpan={6} className="text-center py-6 text-gray-400">No batches near expiry!</td>
              </tr>
            ) : (
              nearExpiry.map((b) => (
                <tr key={b.batchId}>
                  <td className="px-6 py-4 whitespace-nowrap text-sm font-semibold text-gray-900">{b.batchNumber}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-700">{b.medicineId}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-700">{b.quantityAvailable}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm font-mono text-gray-700">
                    LKR {Number(b.unitCost || 0).toFixed(2)}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm font-mono font-semibold text-red-600">
                    LKR {Number(b.totalValuation || 0).toLocaleString("en-US", { minimumFractionDigits: 2 })}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-right text-sm text-gray-500">
                    {b.expiryDate ? new Date(b.expiryDate).toLocaleDateString() : "N/A"}
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
