"use client";

import { useEffect, useState } from "react";
import ProtectedRoute from "@/app/components/ProtectedRoute";
import Sidebar from "@/app/components/Sidebar";
import Topbar from "@/app/components/Topbar";
import { getOrderResults } from "@/services/labService";
import {
  assignLisWorklistItem,
  enterLisResult,
  evaluateLisResultFlags,
  evaluateLisResultRange,
  getLisResultHistory,
  getLisWorklist,
  releaseLisResult,
  verifyLisResult,
} from "@/services/lisService";
import { FaClipboardList, FaCheck, FaPaperPlane, FaExclamationCircle } from "react-icons/fa";

const DEPARTMENTS = ["", "HEMATOLOGY", "BIOCHEMISTRY", "MICROBIOLOGY", "IMMUNOLOGY", "GENERAL"];

export default function LabProcessingPage() {
  const [department, setDepartment] = useState("");
  const [worklist, setWorklist] = useState([]);
  const [selectedOrderId, setSelectedOrderId] = useState("");
  const [results, setResults] = useState([]);
  const [history, setHistory] = useState([]);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [entryForm, setEntryForm] = useState({
    specimenId: "",
    testCode: "",
    resultType: "NUMERIC",
    numericValue: "",
    textValue: "",
    unit: "",
    method: "",
  });

  const loadWorklist = async (dept = department) => {
    try {
      setError("");
      const data = await getLisWorklist(dept, "", 0, 30);
      setWorklist(data.content || []);
    } catch (err) {
      setError(err.message || "Failed to load worklist");
    }
  };

  useEffect(() => {
    loadWorklist("");
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const loadOrderResults = async (orderId) => {
    if (!orderId) return;
    setSelectedOrderId(orderId);
    try {
      const list = await getOrderResults(orderId);
      setResults(list || []);
    } catch (err) {
      setError(err.message || "Failed to load order results");
    }
  };

  const handleEnterResult = async (e) => {
    e.preventDefault();
    if (!selectedOrderId) {
      setError("Select or enter a Lab Order ID first");
      return;
    }
    try {
      setError("");
      const created = await enterLisResult(selectedOrderId, {
        specimenId: entryForm.specimenId,
        testCode: entryForm.testCode,
        resultType: entryForm.resultType,
        numericValue: entryForm.resultType === "NUMERIC" ? Number(entryForm.numericValue) : null,
        textValue: entryForm.resultType === "TEXT" ? entryForm.textValue : null,
        unit: entryForm.unit,
        method: entryForm.method,
      });
      await evaluateLisResultRange(created.id);
      await evaluateLisResultFlags(created.id);
      setMessage(`Entered and evaluated result for ${created.testCode}`);
      await loadOrderResults(selectedOrderId);
    } catch (err) {
      setError(err.message || "Result entry failed");
    }
  };

  return (
    <ProtectedRoute allowedRoles={["ADMIN", "LAB_TECH", "DOCTOR"]}>
      <div className="app-container">
        <Sidebar />
        <div className="main-content">
          <Topbar title="Laboratory Processing & Result Verification" />
          <div className="content-area space-y-6">
            {error && (
              <div className="p-3 rounded bg-red-50 text-red-700 border border-red-200 text-sm flex items-center gap-2">
                <FaExclamationCircle /> {error}
              </div>
            )}
            {message && (
              <div className="p-3 rounded bg-emerald-50 text-emerald-700 border border-emerald-200 text-sm">
                {message}
              </div>
            )}

            <div className="card p-5 space-y-4">
              <div className="flex flex-wrap items-center justify-between gap-3">
                <h2 className="font-bold text-slate-800 dark:text-slate-100 flex items-center gap-2">
                  <FaClipboardList className="text-blue-600" /> Department Worklist
                </h2>
                <select
                  value={department}
                  onChange={(e) => {
                    setDepartment(e.target.value);
                    loadWorklist(e.target.value);
                  }}
                  className="input-field text-sm"
                >
                  {DEPARTMENTS.map((d) => (
                    <option key={d || "ALL"} value={d}>
                      {d || "All Departments"}
                    </option>
                  ))}
                </select>
              </div>
              {worklist.length === 0 ? (
                <p className="text-sm text-slate-500">No items in worklist.</p>
              ) : (
                <div className="overflow-x-auto">
                  <table className="w-full text-sm">
                    <thead>
                      <tr className="border-b text-left text-slate-500">
                        <th className="py-2 pr-3">Order</th>
                        <th className="py-2 pr-3">Test</th>
                        <th className="py-2 pr-3">Department</th>
                        <th className="py-2 pr-3">Stage</th>
                        <th className="py-2 pr-3">Assignee</th>
                        <th className="py-2">Actions</th>
                      </tr>
                    </thead>
                    <tbody>
                      {worklist.map((w) => (
                        <tr key={w.id} className="border-b border-slate-100 dark:border-slate-800">
                          <td className="py-2 pr-3 font-mono text-xs">{w.labOrderId}</td>
                          <td className="py-2 pr-3 font-semibold">{w.testCode || "-"}</td>
                          <td className="py-2 pr-3 text-xs">{w.department}</td>
                          <td className="py-2 pr-3"><span className="badge badge-info text-xs">{w.stage}</span></td>
                          <td className="py-2 pr-3 text-xs">{w.assignedToUserId || "Unassigned"}</td>
                          <td className="py-2 flex gap-2">
                            <button
                              onClick={() => {
                                setEntryForm((prev) => ({
                                  ...prev,
                                  specimenId: w.specimenId || "",
                                  testCode: w.testCode || "",
                                }));
                                loadOrderResults(w.labOrderId);
                              }}
                              className="text-xs text-blue-600 hover:underline"
                            >
                              Open Results
                            </button>
                            <button
                              onClick={async () => {
                                const uid = window.prompt("Enter assignee user ID:");
                                if (uid) {
                                  await assignLisWorklistItem(w.id, uid, "Assigned from worklist UI");
                                  await loadWorklist();
                                }
                              }}
                              className="text-xs text-slate-600 hover:underline"
                            >
                              Assign
                            </button>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>

            <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
              <form onSubmit={handleEnterResult} className="card p-5 space-y-3">
                <h3 className="font-bold text-sm">Enter Result</h3>
                <input
                  required
                  value={selectedOrderId}
                  onChange={(e) => setSelectedOrderId(e.target.value)}
                  placeholder="Lab Order ID"
                  className="input-field w-full text-sm"
                />
                <input
                  required
                  value={entryForm.specimenId}
                  onChange={(e) => setEntryForm({ ...entryForm, specimenId: e.target.value })}
                  placeholder="Specimen ID"
                  className="input-field w-full text-sm"
                />
                <input
                  required
                  value={entryForm.testCode}
                  onChange={(e) => setEntryForm({ ...entryForm, testCode: e.target.value })}
                  placeholder="Test Code"
                  className="input-field w-full text-sm"
                />
                <select
                  value={entryForm.resultType}
                  onChange={(e) => setEntryForm({ ...entryForm, resultType: e.target.value })}
                  className="input-field w-full text-sm"
                >
                  <option value="NUMERIC">NUMERIC</option>
                  <option value="TEXT">TEXT</option>
                </select>
                {entryForm.resultType === "NUMERIC" ? (
                  <input
                    required
                    type="number"
                    step="any"
                    value={entryForm.numericValue}
                    onChange={(e) => setEntryForm({ ...entryForm, numericValue: e.target.value })}
                    placeholder="Measured Numeric Value"
                    className="input-field w-full text-sm"
                  />
                ) : (
                  <input
                    required
                    value={entryForm.textValue}
                    onChange={(e) => setEntryForm({ ...entryForm, textValue: e.target.value })}
                    placeholder="Text Result"
                    className="input-field w-full text-sm"
                  />
                )}
                <input
                  value={entryForm.unit}
                  onChange={(e) => setEntryForm({ ...entryForm, unit: e.target.value })}
                  placeholder="Unit (e.g. g/dL)"
                  className="input-field w-full text-sm"
                />
                <button type="submit" className="btn btn-primary w-full text-sm">
                  Submit &amp; Evaluate Range
                </button>
              </form>

              <div className="lg:col-span-2 card p-5 space-y-3">
                <h3 className="font-bold text-sm">Order Results &amp; Authorization</h3>
                {results.length === 0 ? (
                  <p className="text-xs text-slate-500">No results loaded for the selected order.</p>
                ) : (
                  <div className="space-y-3">
                    {results.map((r) => (
                      <div key={r.id} className="p-3 rounded border border-slate-200 dark:border-slate-700 space-y-1.5">
                        <div className="flex flex-wrap items-center justify-between gap-2">
                          <div className="font-semibold text-sm">
                            {r.testCode} — {r.resultValue} {r.unit}
                            <span className="ml-2 text-xs text-slate-500">Range: {r.referenceRange || "UNAVAILABLE"}</span>
                          </div>
                          <div className="flex gap-2">
                            <span className="badge badge-warning text-xs">{r.abnormalFlag || r.interpretation}</span>
                            <span className="badge badge-info text-xs">{r.workflowStatus}</span>
                          </div>
                        </div>
                        {r.clinicalDisclaimer && (
                          <div className="text-xs text-slate-500">{r.clinicalDisclaimer}</div>
                        )}
                        <div className="flex flex-wrap gap-2 pt-1">
                          {r.workflowStatus === "ENTERED" && (
                            <button
                              onClick={async () => {
                                try {
                                  await verifyLisResult(r.id, "Verified via LIS UI");
                                  await loadOrderResults(selectedOrderId);
                                } catch (err) {
                                  setError(err.message || "Verification failed");
                                }
                              }}
                              className="btn btn-xs btn-secondary flex items-center gap-1"
                            >
                              <FaCheck /> Verify
                            </button>
                          )}
                          {r.workflowStatus === "VERIFIED" && (
                            <button
                              onClick={async () => {
                                try {
                                  await releaseLisResult(r.id, "Authorized and released via LIS UI");
                                  await loadOrderResults(selectedOrderId);
                                } catch (err) {
                                  setError(err.message || "Release blocked (check QC or role)");
                                }
                              }}
                              className="btn btn-xs btn-primary flex items-center gap-1"
                            >
                              <FaPaperPlane /> Authorize &amp; Release
                            </button>
                          )}
                          <button
                            onClick={async () => {
                              const h = await getLisResultHistory(r.id);
                              setHistory(h || []);
                            }}
                            className="btn btn-xs btn-outline"
                          >
                            Audit History
                          </button>
                        </div>
                      </div>
                    ))}
                  </div>
                )}

                {history.length > 0 && (
                  <div className="pt-3 border-t">
                    <div className="font-semibold text-xs mb-1">Verification &amp; Release Audit Trail</div>
                    {history.map((h) => (
                      <div key={h.id} className="text-xs text-slate-600 flex justify-between py-0.5">
                        <span>{h.stage} — {h.notes || "No notes"}</span>
                        <span>{new Date(h.occurredAt).toLocaleString()}</span>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>
          </div>
        </div>
      </div>
    </ProtectedRoute>
  );
}
