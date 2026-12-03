"use client";

import { apiFetch } from "./api";

// --- Clinical Tasks ---
export const getRoleTaskQueue = (role, status = "PENDING", page = 0, size = 20) =>
  apiFetch(`/coordination/tasks/queue/${role}?status=${status}&page=${page}&size=${size}`);

export const getMyTasks = (status = "IN_PROGRESS", page = 0, size = 20) =>
  apiFetch(`/coordination/tasks/my?status=${status}&page=${page}&size=${size}`);

export const createClinicalTask = (data) =>
  apiFetch("/coordination/tasks", {
    method: "POST",
    body: JSON.stringify(data),
  });

export const claimClinicalTask = (id) =>
  apiFetch(`/coordination/tasks/${id}/claim`, { method: "PUT" });

export const completeClinicalTask = (id, notes) =>
  apiFetch(`/coordination/tasks/${id}/complete`, {
    method: "PUT",
    body: JSON.stringify({ notes }),
  });

// --- Clinical Handoffs (SBAR) ---
export const getPendingHandoffs = (page = 0, size = 20) =>
  apiFetch(`/coordination/handoffs/pending?page=${page}&size=${size}`);

export const createHandoff = (data) =>
  apiFetch("/coordination/handoffs", {
    method: "POST",
    body: JSON.stringify(data),
  });

export const acknowledgeHandoff = (id, notes) =>
  apiFetch(`/coordination/handoffs/${id}/acknowledge`, {
    method: "PUT",
    body: JSON.stringify({ notes }),
  });

// --- Checklists ---
export const getPatientChecklists = (patientId) =>
  apiFetch(`/coordination/checklists/patient/${patientId}`);

export const toggleChecklistItem = (checklistId, itemCode, checked) =>
  apiFetch(`/coordination/checklists/${checklistId}/items/${itemCode}?checked=${checked}`, {
    method: "PUT",
  });
