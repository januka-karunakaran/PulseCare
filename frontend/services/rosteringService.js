"use client";

import { apiFetch } from "./api";

// --- Staff Profiles & Availability ---
export const getMyStaffProfile = () => apiFetch("/rostering/staff/profile/me");

export const getDepartmentStaff = (department, page = 0, size = 50) =>
  apiFetch(`/rostering/staff/department/${encodeURIComponent(department)}?page=${page}&size=${size}`);

export const getMyAvailability = () => apiFetch("/rostering/staff/availability/me");

export const updateMyAvailability = (data) =>
  apiFetch("/rostering/staff/availability", {
    method: "PUT",
    body: JSON.stringify(data),
  });

// --- Leave Requests ---
export const getMyLeaves = (page = 0, size = 20) =>
  apiFetch(`/rostering/leaves/my?page=${page}&size=${size}`);

export const requestLeave = (data) =>
  apiFetch("/rostering/leaves", {
    method: "POST",
    body: JSON.stringify(data),
  });

export const approveLeave = (id) =>
  apiFetch(`/rostering/leaves/${id}/approve`, { method: "PUT" });

export const rejectLeave = (id, reason) =>
  apiFetch(`/rostering/leaves/${id}/reject`, {
    method: "PUT",
    body: JSON.stringify({ reason }),
  });

// --- Shift Templates & Assignments ---
export const getShiftTemplates = (department) =>
  apiFetch(`/rostering/shifts/templates/department/${encodeURIComponent(department)}`);

export const assignShift = (data) =>
  apiFetch("/rostering/shifts/assignments", {
    method: "POST",
    body: JSON.stringify(data),
  });

export const getPeriodAssignments = (rosterPeriodId) =>
  apiFetch(`/rostering/shifts/assignments/period/${rosterPeriodId}`);

export const getStaffShifts = (userId, start, end) =>
  apiFetch(`/rostering/shifts/assignments/staff/${userId}?start=${start}&end=${end}`);

// --- Swaps & Publishing ---
export const publishRosterPeriod = (rosterPeriodId) =>
  apiFetch(`/rostering/swaps/periods/${rosterPeriodId}/publish`, { method: "PUT" });

export const initiateShiftSwap = (data) =>
  apiFetch("/rostering/swaps", {
    method: "POST",
    body: JSON.stringify(data),
  });

export const peerAcceptSwap = (id) =>
  apiFetch(`/rostering/swaps/${id}/peer-accept`, { method: "PUT" });

export const managerApproveSwap = (id) =>
  apiFetch(`/rostering/swaps/${id}/manager-approve`, { method: "PUT" });

export const getMySwaps = (page = 0, size = 20) =>
  apiFetch(`/rostering/swaps/my?page=${page}&size=${size}`);

// --- Coverage Analytics ---
export const getDepartmentCoverage = (department, startDate, endDate) =>
  apiFetch(`/rostering/analytics/coverage/department/${encodeURIComponent(department)}?startDate=${startDate}&endDate=${endDate}`);
