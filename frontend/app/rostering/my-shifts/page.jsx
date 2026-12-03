"use client";

import { useState, useEffect } from "react";
import { getMyLeaves, getMySwaps, requestLeave } from "@/services/rosteringService";

export default function MyShiftsPage() {
  const [leaves, setLeaves] = useState([]);
  const [swaps, setSwaps] = useState([]);
  const [loading, setLoading] = useState(true);
  const [leaveForm, setLeaveForm] = useState({
    leaveType: "ANNUAL",
    startDate: "",
    endDate: "",
    reason: "",
  });

  const loadData = async () => {
    try {
      setLoading(true);
      const [lRes, sRes] = await Promise.all([getMyLeaves(), getMySwaps()]);
      if (lRes.success && lRes.data) setLeaves(lRes.data.content || []);
      if (sRes.success && sRes.data) setSwaps(sRes.data.content || []);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleLeaveSubmit = async (e) => {
    e.preventDefault();
    try {
      const res = await requestLeave(leaveForm);
      if (res.success) {
        setLeaveForm({ leaveType: "ANNUAL", startDate: "", endDate: "", reason: "" });
        loadData();
      }
    } catch (err) {
      alert("Error: " + (err.message || "Failed to request leave"));
    }
  };

  return (
    <div className="p-6 space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-gray-900">My Shifts, Leave & Swaps</h1>
        <p className="text-sm text-gray-500">Self-service staff portal for leave requests and peer shift swaps</p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white p-5 rounded-lg border border-gray-200 shadow-sm space-y-4">
          <h2 className="text-lg font-semibold text-gray-900">Request Leave</h2>
          <form onSubmit={handleLeaveSubmit} className="space-y-3">
            <div>
              <label className="block text-xs font-medium text-gray-700">Leave Type</label>
              <select
                value={leaveForm.leaveType}
                onChange={(e) => setLeaveForm({ ...leaveForm, leaveType: e.target.value })}
                className="mt-1 block w-full border border-gray-300 rounded-md p-2 text-sm"
              >
                <option value="ANNUAL">Annual</option>
                <option value="SICK">Sick</option>
                <option value="STUDY">Study</option>
                <option value="EMERGENCY">Emergency</option>
              </select>
            </div>
            <div className="grid grid-cols-2 gap-3">
              <div>
                <label className="block text-xs font-medium text-gray-700">Start Date</label>
                <input
                  required
                  type="date"
                  value={leaveForm.startDate}
                  onChange={(e) => setLeaveForm({ ...leaveForm, startDate: e.target.value })}
                  className="mt-1 block w-full border border-gray-300 rounded-md p-2 text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-gray-700">End Date</label>
                <input
                  required
                  type="date"
                  value={leaveForm.endDate}
                  onChange={(e) => setLeaveForm({ ...leaveForm, endDate: e.target.value })}
                  className="mt-1 block w-full border border-gray-300 rounded-md p-2 text-sm"
                />
              </div>
            </div>
            <div>
              <label className="block text-xs font-medium text-gray-700">Reason</label>
              <input
                required
                type="text"
                value={leaveForm.reason}
                onChange={(e) => setLeaveForm({ ...leaveForm, reason: e.target.value })}
                className="mt-1 block w-full border border-gray-300 rounded-md p-2 text-sm"
              />
            </div>
            <button
              type="submit"
              className="px-4 py-2 bg-indigo-600 text-white rounded-md hover:bg-indigo-700 text-sm font-medium"
            >
              Submit Leave Request
            </button>
          </form>
        </div>

        <div className="bg-white p-5 rounded-lg border border-gray-200 shadow-sm space-y-4">
          <h2 className="text-lg font-semibold text-gray-900">My Leave History</h2>
          {loading ? (
            <p className="text-sm text-gray-400">Loading...</p>
          ) : leaves.length === 0 ? (
            <p className="text-sm text-gray-400">No leave requests found.</p>
          ) : (
            <ul className="divide-y divide-gray-200">
              {leaves.map((l) => (
                <li key={l.id} className="py-3 flex justify-between items-center">
                  <div>
                    <div className="text-sm font-medium text-gray-900">{l.leaveType} ({l.startDate} to {l.endDate})</div>
                    <div className="text-xs text-gray-500">{l.reason}</div>
                  </div>
                  <span className="px-2 py-1 text-xs font-semibold rounded-full bg-blue-100 text-blue-800">{l.status}</span>
                </li>
              ))}
            </ul>
          )}
        </div>
      </div>

      <div className="bg-white p-5 rounded-lg border border-gray-200 shadow-sm space-y-4">
        <h2 className="text-lg font-semibold text-gray-900">My Shift Swaps</h2>
        {swaps.length === 0 ? (
          <p className="text-sm text-gray-400">No shift swap requests found.</p>
        ) : (
          <ul className="divide-y divide-gray-200">
            {swaps.map((s) => (
              <li key={s.id} className="py-3 flex justify-between items-center">
                <div>
                  <div className="text-sm font-medium text-gray-900">Swap with {s.targetName}</div>
                  <div className="text-xs text-gray-500">{s.reason}</div>
                </div>
                <span className="px-2 py-1 text-xs font-semibold rounded-full bg-amber-100 text-amber-800">{s.status}</span>
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  );
}
