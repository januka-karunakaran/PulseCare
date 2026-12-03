"use client";

import { useState, useEffect } from "react";
import { getDepartmentCoverage, getShiftTemplates } from "@/services/rosteringService";

export default function RosterSchedulePage() {
  const [department, setDepartment] = useState("ICU");
  const [coverage, setCoverage] = useState(null);
  const [templates, setTemplates] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const today = new Date().toISOString().split("T")[0];
  const nextWeek = new Date(Date.now() + 6 * 86400000).toISOString().split("T")[0];

  useEffect(() => {
    async function load() {
      try {
        setLoading(true);
        const [covRes, tplRes] = await Promise.all([
          getDepartmentCoverage(department, today, nextWeek),
          getShiftTemplates(department),
        ]);
        if (covRes.success) setCoverage(covRes.data);
        if (tplRes.success) setTemplates(tplRes.data || []);
      } catch (err) {
        setError(err.message || "Failed to load department schedule");
      } finally {
        setLoading(false);
      }
    }
    load();
  }, [department, today, nextWeek]);

  return (
    <div className="p-6 space-y-6">
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Department Shift Roster & Coverage</h1>
          <p className="text-sm text-gray-500">Monitor 7-day shift coverage, understaffed slots, and on-call staff</p>
        </div>
        <select
          value={department}
          onChange={(e) => setDepartment(e.target.value)}
          className="border border-gray-300 rounded-md px-3 py-2 text-sm bg-white"
        >
          <option value="ICU">ICU</option>
          <option value="EMERGENCY">Emergency</option>
          <option value="PHARMACY">Pharmacy</option>
          <option value="GENERAL_WARD">General Ward</option>
        </select>
      </div>

      {error && <div className="p-4 bg-red-50 text-red-700 rounded-md">{error}</div>}

      {loading ? (
        <div className="p-8 text-center text-gray-500">Loading roster coverage...</div>
      ) : (
        <>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <div className="bg-white p-5 rounded-lg border border-gray-200 shadow-sm">
              <div className="text-xs uppercase font-semibold text-gray-500">Overall Coverage</div>
              <div className="text-2xl font-bold text-emerald-600 mt-2">
                {coverage?.overallCoveragePercentage ?? 100}%
              </div>
              <div className="text-xs text-gray-400 mt-1">{coverage?.totalScheduledShifts ?? 0} shifts scheduled</div>
            </div>
            <div className="bg-white p-5 rounded-lg border border-gray-200 shadow-sm">
              <div className="text-xs uppercase font-semibold text-red-500">Understaffed Days</div>
              <div className="text-2xl font-bold text-red-600 mt-2">
                {coverage?.totalUnderstaffedSlots ?? 0}
              </div>
              <div className="text-xs text-gray-400 mt-1">Next 7 days</div>
            </div>
            <div className="bg-white p-5 rounded-lg border border-gray-200 shadow-sm">
              <div className="text-xs uppercase font-semibold text-gray-500">Active Shift Templates</div>
              <div className="text-2xl font-bold text-indigo-600 mt-2">{templates.length}</div>
              <div className="text-xs text-gray-400 mt-1">Configured for {department}</div>
            </div>
          </div>

          <div className="bg-white shadow rounded-lg overflow-hidden border border-gray-200">
            <div className="p-4 border-b border-gray-200 bg-gray-50">
              <h2 className="text-md font-bold text-gray-900">7-Day Shift Grid</h2>
            </div>
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Date</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Required</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Scheduled</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Status</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Assigned Staff</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {(coverage?.dailyBreakdown || []).map((day) => (
                  <tr key={day.date}>
                    <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">{day.date}</td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-700">{day.requiredHeadcount}</td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-700">{day.actualScheduledHeadcount}</td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${
                        day.understaffed ? "bg-red-100 text-red-800" : "bg-green-100 text-green-800"
                      }`}>
                        {day.understaffed ? "UNDERSTAFFED" : "COVERED"}
                      </span>
                    </td>
                    <td className="px-6 py-4 text-sm text-gray-600">
                      {(day.scheduledStaffNames || []).join(", ") || "None"}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}
    </div>
  );
}
