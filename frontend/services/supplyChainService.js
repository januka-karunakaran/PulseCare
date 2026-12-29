import { apiFetch } from "./api";

export const supplyChainService = {
  getAnalyticsSummary: (facilityId = "DEFAULT") =>
    apiFetch("/supply-chain/analytics/summary", { headers: { "X-Facility-Id": facilityId } }),

  listItems: (params = {}, facilityId = "DEFAULT") => {
    const qs = new URLSearchParams();
    if (params.classification) qs.set("classification", params.classification);
    if (params.status) qs.set("status", params.status);
    if (params.query) qs.set("query", params.query);
    return apiFetch(`/supply-chain/items?${qs.toString()}`, { headers: { "X-Facility-Id": facilityId } });
  },

  createItem: (item, facilityId = "DEFAULT") =>
    apiFetch("/supply-chain/items", {
      method: "POST",
      headers: { "X-Facility-Id": facilityId },
      body: JSON.stringify(item),
    }),

  listLocations: (facilityId = "DEFAULT") =>
    apiFetch("/supply-chain/locations", { headers: { "X-Facility-Id": facilityId } }),

  getBalancesByLocation: (locationId, facilityId = "DEFAULT") =>
    apiFetch(`/supply-chain/balances/location/${encodeURIComponent(locationId)}`, {
      headers: { "X-Facility-Id": facilityId },
    }),

  listExpiringBatches: (withinDays = 60, facilityId = "DEFAULT") =>
    apiFetch(`/supply-chain/expiry/near-expiry?warningDays=${withinDays}`, {
      headers: { "X-Facility-Id": facilityId },
    }),

  listLedger: (facilityId = "DEFAULT") =>
    apiFetch("/supply-chain/ledger", { headers: { "X-Facility-Id": facilityId } }),

  listSuppliers: (facilityId = "DEFAULT") =>
    apiFetch("/supply-chain/suppliers", { headers: { "X-Facility-Id": facilityId } }),

  createSupplier: (supplier, facilityId = "DEFAULT") =>
    apiFetch("/supply-chain/suppliers", {
      method: "POST",
      headers: { "X-Facility-Id": facilityId },
      body: JSON.stringify(supplier),
    }),

  listRequisitions: (facilityId = "DEFAULT") =>
    apiFetch("/supply-chain/requisitions", { headers: { "X-Facility-Id": facilityId } }),

  approveRequisition: (id, notes = "", facilityId = "DEFAULT") =>
    apiFetch(`/supply-chain/requisitions/${encodeURIComponent(id)}/approve?notes=${encodeURIComponent(notes)}`, {
      method: "POST",
      headers: { "X-Facility-Id": facilityId },
    }),

  listPurchaseOrders: (facilityId = "DEFAULT") =>
    apiFetch("/supply-chain/purchase-orders", { headers: { "X-Facility-Id": facilityId } }),

  listGoodsReceipts: (facilityId = "DEFAULT") =>
    apiFetch("/supply-chain/goods-receipts", { headers: { "X-Facility-Id": facilityId } }),

  listTransfers: (facilityId = "DEFAULT") =>
    apiFetch("/supply-chain/transfers", { headers: { "X-Facility-Id": facilityId } }),

  listAdjustments: (facilityId = "DEFAULT") =>
    apiFetch("/supply-chain/adjustments", { headers: { "X-Facility-Id": facilityId } }),

  listStockCounts: (facilityId = "DEFAULT") =>
    apiFetch("/supply-chain/stock-counts", { headers: { "X-Facility-Id": facilityId } }),

  listQuarantine: (facilityId = "DEFAULT") =>
    apiFetch("/supply-chain/quarantine", { headers: { "X-Facility-Id": facilityId } }),

  listValuationSnapshots: (facilityId = "DEFAULT") =>
    apiFetch("/supply-chain/valuation/snapshots", { headers: { "X-Facility-Id": facilityId } }),

  getProcurementReport: (facilityId = "DEFAULT") =>
    apiFetch("/supply-chain/reports/procurement", { headers: { "X-Facility-Id": facilityId } }),

  listLowStockAlerts: (facilityId = "DEFAULT") =>
    apiFetch("/supply-chain/alerts", { headers: { "X-Facility-Id": facilityId } }),
};
