"use client";

import { apiFetch } from "./api";

// Organizations, Systems, Endpoints
export const getInteropOrganizations = () => apiFetch("/interop/organizations");
export const registerInteropOrganization = (data) =>
  apiFetch("/interop/organizations", { method: "POST", body: JSON.stringify(data) });
export const updateInteropOrgStatus = (id, status) =>
  apiFetch(`/interop/organizations/${id}/status?status=${status}`, { method: "POST" });

export const getInteropSystems = () => apiFetch("/interop/systems");
export const registerInteropSystem = (data) =>
  apiFetch("/interop/systems", { method: "POST", body: JSON.stringify(data) });

export const getInteropEndpoints = () => apiFetch("/interop/endpoints");
export const configureInteropEndpoint = (data) =>
  apiFetch("/interop/endpoints", { method: "POST", body: JSON.stringify(data) });
export const recordEndpointHealth = (id, status) =>
  apiFetch(`/interop/endpoints/${id}/health?status=${encodeURIComponent(status)}`, { method: "POST" });

// FHIR Validation, Terminology, Import, Export
export const validateFhirResource = (resource) =>
  apiFetch("/interop/fhir/validate", { method: "POST", body: JSON.stringify(resource) });
export const getRecentFhirValidations = () => apiFetch("/interop/fhir/validations");
export const getTerminologyStatus = () => apiFetch("/interop/fhir/terminology/status");
export const importFhirResource = (sourceOrganizationId, patientId, idempotencyKey, resource) =>
  apiFetch(
    `/interop/fhir/import?sourceOrganizationId=${encodeURIComponent(sourceOrganizationId)}${patientId ? `&patientId=${encodeURIComponent(patientId)}` : ""}`,
    {
      method: "POST",
      headers: idempotencyKey ? { "Idempotency-Key": idempotencyKey } : {},
      body: JSON.stringify(resource),
    }
  );
export const exportPatientFhirBundle = (patientId) =>
  apiFetch(`/interop/fhir/export/patients/${encodeURIComponent(patientId)}`);
export const getRecentFhirExchanges = () => apiFetch("/interop/fhir/exchanges");

// MPI & Identity Matching
export const registerPatientIdentifier = (params) => {
  const qs = new URLSearchParams(params).toString();
  return apiFetch(`/interop/mpi/identifiers?${qs}`, { method: "POST" });
};
export const getPatientIdentifiers = (patientId) =>
  apiFetch(`/interop/mpi/identifiers/patients/${encodeURIComponent(patientId)}`);
export const findMpiCandidates = (params) => {
  const qs = new URLSearchParams(params).toString();
  return apiFetch(`/interop/mpi/match?${qs}`, { method: "POST" });
};
export const getPendingMpiCandidates = () => apiFetch("/interop/mpi/candidates/pending");
export const reviewMpiCandidate = (candidateId, confirmMatch, reason) =>
  apiFetch(
    `/interop/mpi/candidates/${candidateId}/review?confirmMatch=${confirmMatch}&reason=${encodeURIComponent(reason)}`,
    { method: "POST" }
  );
export const scanDuplicatePatients = () => apiFetch("/interop/mpi/duplicates/scan", { method: "POST" });
export const getPendingMergeRequests = () => apiFetch("/interop/mpi/merge-requests/pending");
export const requestPatientMerge = (survivingPatientId, sourcePatientId, reason) =>
  apiFetch(
    `/interop/mpi/merge-requests?survivingPatientId=${encodeURIComponent(survivingPatientId)}&sourcePatientId=${encodeURIComponent(sourcePatientId)}&reason=${encodeURIComponent(reason)}`,
    { method: "POST" }
  );
export const approvePatientMerge = (mergeRequestId) =>
  apiFetch(`/interop/mpi/merge-requests/${mergeRequestId}/approve`, { method: "POST" });

// HL7, Transactions, Dead-Letters, Consent, Monitoring, Audit
export const getHl7Status = () => apiFetch("/interop/hl7/status");
export const parseHl7Message = (rawHl7) =>
  apiFetch("/interop/hl7/parse", { method: "POST", body: rawHl7, headers: { "Content-Type": "text/plain" } });
export const ingestInboundHl7 = (sourceOrganizationId, rawHl7) =>
  apiFetch(`/interop/hl7/inbound?sourceOrganizationId=${encodeURIComponent(sourceOrganizationId)}`, {
    method: "POST",
    body: rawHl7,
    headers: { "Content-Type": "text/plain" },
  });
export const getRecentHl7Messages = () => apiFetch("/interop/hl7/messages");
export const getInteropTransactions = (status = "") =>
  apiFetch(`/interop/transactions${status ? `?status=${status}` : ""}`);
export const getDeadLetters = () => apiFetch("/interop/transactions/dead-letters");
export const replayDeadLetter = (deadLetterId) =>
  apiFetch(`/interop/transactions/dead-letters/${deadLetterId}/replay`, { method: "POST" });
export const evaluateInteropConsent = (patientId) =>
  apiFetch(`/interop/consent/evaluate?patientId=${encodeURIComponent(patientId)}`, { method: "POST" });
export const getRecentConsentDecisions = () => apiFetch("/interop/consent/recent");
export const getInteropMonitoringSummary = () => apiFetch("/interop/monitoring/summary");
export const getInteropAuditEvents = () => apiFetch("/interop/audit");
