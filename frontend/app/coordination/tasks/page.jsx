"use client";

import { useState, useEffect } from "react";
import { getRoleTaskQueue, claimClinicalTask, completeClinicalTask } from "@/services/coordinationService";

export default function ClinicalTasksPage() {
  const [role, setRole] = useState("NURSE");
  const [tasks, setTasks] = useState([]);
  const [loading, setLoading] = useState(true);

  const loadTasks = async () => {
    try {
      setLoading(true);
      const res = await getRoleTaskQueue(role, "PENDING");
      if (res.success && res.data) {
        setTasks(res.data.content || []);
      }
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadTasks();
  }, [role]);

  const handleClaim = async (id) => {
    await claimClinicalTask(id);
    loadTasks();
  };

  const handleComplete = async (id) => {
    const notes = prompt("Enter completion notes:");
    await completeClinicalTask(id, notes || "Completed");
    loadTasks();
  };

  return (
    <div className="p-6 space-y-6">
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Care Team Task Inbox</h1>
          <p className="text-sm text-gray-500">Claim and complete clinical care tasks by role queue</p>
        </div>
        <select
          value={role}
          onChange={(e) => setRole(e.target.value)}
          className="border border-gray-300 rounded-md px-3 py-2 text-sm bg-white"
        >
          <option value="NURSE">Nurse Queue</option>
          <option value="DOCTOR">Doctor Queue</option>
          <option value="PHARMACIST">Pharmacist Queue</option>
          <option value="LAB_TECHNICIAN">Lab Tech Queue</option>
        </select>
      </div>

      <div className="bg-white shadow rounded-lg overflow-hidden border border-gray-200">
        <table className="min-w-full divide-y divide-gray-200">
          <thead className="bg-gray-50">
            <tr>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Task</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Department</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Priority</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Status</th>
              <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase">Actions</th>
            </tr>
          </thead>
          <tbody className="bg-white divide-y divide-gray-200">
            {loading ? (
              <tr><td colSpan={5} className="text-center py-8 text-gray-400">Loading tasks...</td></tr>
            ) : tasks.length === 0 ? (
              <tr><td colSpan={5} className="text-center py-8 text-gray-400">No pending tasks in {role} queue.</td></tr>
            ) : (
              tasks.map((t) => (
                <tr key={t.id}>
                  <td className="px-6 py-4">
                    <div className="text-sm font-semibold text-gray-900">{t.title}</div>
                    <div className="text-xs text-gray-500">{t.description}</div>
                  </td>
                  <td className="px-6 py-4 text-sm text-gray-700">{t.department}</td>
                  <td className="px-6 py-4">
                    <span className={`px-2 inline-flex text-xs font-semibold rounded-full ${
                      t.priority === "STAT" || t.priority === "HIGH" ? "bg-red-100 text-red-800" : "bg-blue-100 text-blue-800"
                    }`}>
                      {t.priority}
                    </span>
                  </td>
                  <td className="px-6 py-4 text-sm text-gray-700">{t.status}</td>
                  <td className="px-6 py-4 text-right text-sm space-x-2">
                    <button onClick={() => handleClaim(t.id)} className="text-indigo-600 hover:text-indigo-900">Claim</button>
                    <button onClick={() => handleComplete(t.id)} className="text-emerald-600 hover:text-emerald-900">Complete</button>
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
