"use client";

import { apiFetch } from "./api";

// --- Suppliers ---
export const getSuppliers = (page = 0, size = 20, activeOnly = false) =>
  apiFetch(`/procurement/suppliers?page=${page}&size=${size}&activeOnly=${activeOnly}`);

export const getSupplierById = (id) => apiFetch(`/procurement/suppliers/${id}`);

export const createSupplier = (data) =>
  apiFetch("/procurement/suppliers", {
    method: "POST",
    body: JSON.stringify(data),
  });

export const updateSupplier = (id, data) =>
  apiFetch(`/procurement/suppliers/${id}`, {
    method: "PUT",
    body: JSON.stringify(data),
  });

export const approveSupplier = (id) =>
  apiFetch(`/procurement/suppliers/${id}/approve`, { method: "PUT" });

export const suspendSupplier = (id, reason) =>
  apiFetch(`/procurement/suppliers/${id}/suspend?reason=${encodeURIComponent(reason || "")}`, { method: "PUT" });

// --- Purchase Requisitions ---
export const getRequisitions = (status, priority, page = 0, size = 20) => {
  let url = `/procurement/requisitions?page=${page}&size=${size}`;
  if (status) url += `&status=${status}`;
  if (priority) url += `&priority=${priority}`;
  return apiFetch(url);
};

export const createRequisition = (data) =>
  apiFetch("/procurement/requisitions", {
    method: "POST",
    body: JSON.stringify(data),
  });

export const approveRequisition = (id, comments) =>
  apiFetch(`/procurement/requisitions/${id}/approve`, {
    method: "POST",
    body: JSON.stringify({ comments }),
  });

export const rejectRequisition = (id, reason) =>
  apiFetch(`/procurement/requisitions/${id}/reject`, {
    method: "POST",
    body: JSON.stringify({ reason }),
  });

// --- Purchase Orders ---
export const getPurchaseOrders = (page = 0, size = 20, supplierId, status) => {
  let url = `/procurement/purchase-orders?page=${page}&size=${size}`;
  if (supplierId) url += `&supplierId=${supplierId}`;
  if (status) url += `&status=${status}`;
  return apiFetch(url);
};

export const createPurchaseOrder = (data) =>
  apiFetch("/procurement/purchase-orders", {
    method: "POST",
    body: JSON.stringify(data),
  });

export const approvePurchaseOrder = (id, comments) =>
  apiFetch(`/procurement/purchase-orders/${id}/approve`, {
    method: "PUT",
    body: JSON.stringify({ comments }),
  });

export const amendPurchaseOrder = (id, data) =>
  apiFetch(`/procurement/purchase-orders/${id}/amend`, {
    method: "POST",
    body: JSON.stringify(data),
  });

// --- Goods Receipt Notes (GRN) ---
export const getGoodsReceipts = (page = 0, size = 20) =>
  apiFetch(`/procurement/goods-receipts?page=${page}&size=${size}`);

export const createGoodsReceipt = (data) =>
  apiFetch("/procurement/goods-receipts", {
    method: "POST",
    body: JSON.stringify(data),
  });

// --- Returns & Recalls ---
export const getSupplierReturns = (page = 0, size = 20) =>
  apiFetch(`/procurement/returns?page=${page}&size=${size}`);

export const createSupplierReturn = (data) =>
  apiFetch("/procurement/returns", {
    method: "POST",
    body: JSON.stringify(data),
  });

export const getBatchRecalls = (page = 0, size = 20) =>
  apiFetch(`/procurement/recalls?page=${page}&size=${size}`);

export const initiateBatchRecall = (data) =>
  apiFetch("/procurement/recalls", {
    method: "POST",
    body: JSON.stringify(data),
  });

// --- Analytics & Valuation ---
export const getInventoryValuationSummary = () =>
  apiFetch("/procurement/analytics/valuation/summary");

export const getBatchesValuation = () =>
  apiFetch("/procurement/analytics/valuation/batches");

export const getNearExpiryBatches = (thresholdDays = 90) =>
  apiFetch(`/procurement/analytics/valuation/near-expiry?thresholdDays=${thresholdDays}`);

export const getSupplierPerformance = () =>
  apiFetch("/procurement/analytics/suppliers/performance");
