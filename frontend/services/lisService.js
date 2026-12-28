"use client";

import { apiFetch } from "./api";

// Catalog
export const createLisTest = (data) =>
  apiFetch("/lis/catalog/tests", { method: "POST", body: JSON.stringify(data) });
export const updateLisTest = (id, data) =>
  apiFetch(`/lis/catalog/tests/${id}`, { method: "PUT", body: JSON.stringify(data) });
export const activateLisTest = (id) =>
  apiFetch(`/lis/catalog/tests/${id}/activate`, { method: "POST" });
export const deactivateLisTest = (id) =>
  apiFetch(`/lis/catalog/tests/${id}/deactivate`, { method: "POST" });
export const getLisTestsByDepartment = (department) =>
  apiFetch(`/lis/catalog/departments/${department}/tests`);
export const getLisTestHistory = (id) =>
  apiFetch(`/lis/catalog/tests/${id}/history`);

// Reference Ranges
export const createReferenceRange = (data) =>
  apiFetch("/lis/reference-ranges", { method: "POST", body: JSON.stringify(data) });
export const approveReferenceRange = (id) =>
  apiFetch(`/lis/reference-ranges/${id}/approve`, { method: "POST" });
export const getReferenceRangesForTest = (testCode) =>
  apiFetch(`/lis/reference-ranges/tests/${encodeURIComponent(testCode)}`);

// Orders
export const createLisOrder = (data) =>
  apiFetch("/lis/orders", { method: "POST", body: JSON.stringify(data) });
export const getLisOrder = (orderId) => apiFetch(`/lis/orders/${orderId}`);
export const transitionLisOrder = (orderId, targetStatus, reason = "") =>
  apiFetch(`/lis/orders/${orderId}/transition?targetStatus=${targetStatus}&reason=${encodeURIComponent(reason)}`, { method: "POST" });
export const getLisOrderHistory = (orderId) => apiFetch(`/lis/orders/${orderId}/history`);

// Specimens, Barcodes, Accessioning, Rejection, Recollection
export const collectLisSpecimen = (orderId, data) =>
  apiFetch(`/lis/specimens/orders/${orderId}/collect`, { method: "POST", body: JSON.stringify(data) });
export const assignSpecimenBarcode = (specimenId, barcode = "") =>
  apiFetch(`/lis/specimens/${specimenId}/barcode${barcode ? `?barcode=${encodeURIComponent(barcode)}` : ""}`, { method: "POST" });
export const lookupSpecimenByBarcode = (barcodeValue, expectedPatientId = "") =>
  apiFetch(`/lis/specimens/barcode/${encodeURIComponent(barcodeValue)}${expectedPatientId ? `?expectedPatientId=${encodeURIComponent(expectedPatientId)}` : ""}`);
export const accessionLisSpecimen = (specimenId, accessionNumber = "") =>
  apiFetch(`/lis/specimens/${specimenId}/accession${accessionNumber ? `?accessionNumber=${encodeURIComponent(accessionNumber)}` : ""}`, { method: "POST" });
export const getOrderSpecimensLis = (orderId) => apiFetch(`/lis/specimens/orders/${orderId}`);
export const getSpecimenEventsLis = (specimenId) => apiFetch(`/lis/specimens/${specimenId}/events`);
export const rejectLisSpecimen = (specimenId, data) =>
  apiFetch(`/lis/specimens/${specimenId}/reject`, { method: "POST", body: JSON.stringify(data) });
export const requestSpecimenRecollection = (specimenId, notes = "") =>
  apiFetch(`/lis/specimens/${specimenId}/recollection-request?notes=${encodeURIComponent(notes)}`, { method: "POST" });
export const completeSpecimenRecollection = (requestId, data) =>
  apiFetch(`/lis/specimens/recollections/${requestId}/collect`, { method: "POST", body: JSON.stringify(data) });

// Worklist & Processing
export const getLisWorklist = (department = "", stage = "", page = 0, size = 20) => {
  const params = new URLSearchParams({ page: String(page), size: String(size) });
  if (department) params.set("department", department);
  if (stage) params.set("stage", stage);
  return apiFetch(`/lis/worklist?${params.toString()}`);
};
export const enqueueLisWorklist = (orderId, specimenId, testCode = "", department = "") => {
  const params = new URLSearchParams({ orderId, specimenId });
  if (testCode) params.set("testCode", testCode);
  if (department) params.set("department", department);
  return apiFetch(`/lis/worklist?${params.toString()}`, { method: "POST" });
};
export const assignLisWorklistItem = (itemId, assigneeUserId, reason = "") =>
  apiFetch(`/lis/worklist/${itemId}/assign?assigneeUserId=${encodeURIComponent(assigneeUserId)}&reason=${encodeURIComponent(reason)}`, { method: "POST" });
export const startLisProcessing = (specimenId, testCode = "", instrumentId = "", method = "") => {
  const params = new URLSearchParams();
  if (testCode) params.set("testCode", testCode);
  if (instrumentId) params.set("instrumentId", instrumentId);
  if (method) params.set("method", method);
  return apiFetch(`/lis/processing/specimens/${specimenId}/start?${params.toString()}`, { method: "POST" });
};
export const transitionLisProcessing = (recordId, targetStage, notes = "") =>
  apiFetch(`/lis/processing/${recordId}/transition?targetStage=${targetStage}&notes=${encodeURIComponent(notes)}`, { method: "POST" });
export const getSpecimenProcessing = (specimenId) => apiFetch(`/lis/processing/specimens/${specimenId}`);

// Results, Evaluation, Verification, Publication
export const enterLisResult = (orderId, data) =>
  apiFetch(`/lis/results/orders/${orderId}`, { method: "POST", body: JSON.stringify(data) });
export const evaluateLisResultRange = (resultId) =>
  apiFetch(`/lis/results/${resultId}/evaluate-range`, { method: "POST" });
export const evaluateLisResultFlags = (resultId) =>
  apiFetch(`/lis/results/${resultId}/evaluate-flags`, { method: "POST" });
export const verifyLisResult = (resultId, notes = "") =>
  apiFetch(`/lis/results/${resultId}/verify?notes=${encodeURIComponent(notes)}`, { method: "POST" });
export const releaseLisResult = (resultId, notes = "") =>
  apiFetch(`/lis/results/${resultId}/release?notes=${encodeURIComponent(notes)}`, { method: "POST" });
export const amendLisResult = (resultId, reason, data) =>
  apiFetch(`/lis/results/${resultId}/amend?reason=${encodeURIComponent(reason)}`, { method: "POST", body: JSON.stringify(data) });
export const getLisResultHistory = (resultId) => apiFetch(`/lis/results/${resultId}/history`);

// Critical Alerts, QC, Analyzers, TAT
export const getOpenCriticalAlerts = () => apiFetch("/lis/critical-alerts/open");
export const evaluateCriticalAlert = (resultId) =>
  apiFetch(`/lis/critical-alerts/evaluate/${resultId}`, { method: "POST" });
export const acknowledgeCriticalAlert = (alertId, notes = "") =>
  apiFetch(`/lis/critical-alerts/${alertId}/acknowledge?notes=${encodeURIComponent(notes)}`, { method: "POST" });
export const escalateCriticalAlert = (alertId, escalateToUserId, reason = "") =>
  apiFetch(`/lis/critical-alerts/${alertId}/escalate?escalateToUserId=${encodeURIComponent(escalateToUserId)}&reason=${encodeURIComponent(reason)}`, { method: "POST" });
export const recordQcRun = (data) =>
  apiFetch("/lis/qc", { method: "POST", body: JSON.stringify(data) });
export const getRecentQcRuns = () => apiFetch("/lis/qc");
export const approveQcRun = (qcId) =>
  apiFetch(`/lis/qc/${qcId}/approve`, { method: "POST" });
export const getAnalyzerStatus = () => apiFetch("/lis/analyzers/status");
export const getRecentAnalyzerMessages = () => apiFetch("/lis/analyzers/messages");
export const getLisTatSummary = (department = "") =>
  apiFetch(`/lis/analytics/tat${department ? `?department=${department}` : ""}`);
