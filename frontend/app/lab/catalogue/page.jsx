"use client";

import { useEffect, useState } from "react";
import ProtectedRoute from "@/app/components/ProtectedRoute";
import Sidebar from "@/app/components/Sidebar";
import Topbar from "@/app/components/Topbar";
import { searchLabTests } from "@/services/labService";
import {
  activateLisTest,
  approveReferenceRange,
  createLisTest,
  createReferenceRange,
  deactivateLisTest,
  getLisTestHistory,
  getReferenceRangesForTest,
} from "@/services/lisService";
import { FaFlask, FaPlus, FaHistory, FaCheckCircle, FaTimesCircle } from "react-icons/fa";

const DEPARTMENTS = [
  "HEMATOLOGY",
  "BIOCHEMISTRY",
  "MICROBIOLOGY",
  "IMMUNOLOGY",
  "HISTOPATHOLOGY",
  "MOLECULAR",
  "URINALYSIS",
  "SEROLOGY",
  "GENERAL",
];

export default function LabCataloguePage() {
  const [tests, setTests] = useState([]);
  const [query, setQuery] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [selectedTest, setSelectedTest] = useState(null);
  const [ranges, setRanges] = useState([]);
  const [history, setHistory] = useState([]);
  const [form, setForm] = useState({
    testCode: "",
    testName: "",
    category: "Hematology",
    specimenType: "EDTA Whole Blood",
    defaultUnit: "g/dL",
    department: "HEMATOLOGY",
    resultType: "NUMERIC",
    requiresQc: false,
  });
  const [rangeForm, setRangeForm] = useState({
    sex: "ALL",
    unit: "g/dL",
    lowNormal: "",
    highNormal: "",
  });

  const loadTests = async (q = query) => {
    try {
      setLoading(true);
      setError("");
      const data = await searchLabTests(q, 0, 50);
      setTests(data.content || []);
    } catch (err) {
      setError(err.message || "Failed to load test catalogue");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadTests("");
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const handleCreateTest = async (e) => {
    e.preventDefault();
    try {
      setError("");
      await createLisTest(form);
      setForm({ ...form, testCode: "", testName: "" });
      await loadTests();
    } catch (err) {
      setError(err.message || "Failed to create test definition");
    }
  };

  const inspectTest = async (test) => {
    setSelectedTest(test);
    try {
      const [rList, hList] = await Promise.all([
        getReferenceRangesForTest(test.testCode),
        getLisTestHistory(test.id),
      ]);
      setRanges(rList || []);
      setHistory(hList || []);
      setRangeForm((prev) => ({ ...prev, unit: test.defaultUnit || prev.unit }));
    } catch (err) {
      setError(err.message || "Failed to load test details");
    }
  };

  const handleCreateRange = async (e) => {
    e.preventDefault();
    if (!selectedTest) return;
    try {
      await createReferenceRange({
        testCode: selectedTest.testCode,
        sex: rangeForm.sex,
        unit: rangeForm.unit,
        lowNormal: rangeForm.lowNormal ? Number(rangeForm.lowNormal) : null,
        highNormal: rangeForm.highNormal ? Number(rangeForm.highNormal) : null,
      });
      await inspectTest(selectedTest);
    } catch (err) {
      setError(err.message || "Failed to create reference range");
    }
  };

  return (
    <ProtectedRoute allowedRoles={["ADMIN", "LAB_TECH", "DOCTOR"]}>
      <div className="app-container">
        <Sidebar />
        <div className="main-content">
          <Topbar title="LIS Test Catalogue & Reference Ranges" />
          <div className="content-area space-y-6">
            {error && (
              <div className="p-3 rounded-lg bg-red-50 text-red-700 border border-red-200 text-sm">
                {error}
              </div>
            )}

            <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
              <div className="lg:col-span-2 card p-5 space-y-4">
                <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
                  <h2 className="font-bold text-slate-800 dark:text-slate-100 flex items-center gap-2">
                    <FaFlask className="text-blue-600" /> Laboratory Test Catalogue
                  </h2>
                  <div className="flex gap-2">
                    <input
                      type="text"
                      value={query}
                      onChange={(e) => setQuery(e.target.value)}
                      placeholder="Search code or name..."
                      className="input-field text-sm"
                    />
                    <button onClick={() => loadTests(query)} className="btn btn-secondary text-sm">
                      Search
                    </button>
                  </div>
                </div>

                {loading ? (
                  <p className="text-sm text-slate-500">Loading catalogue...</p>
                ) : tests.length === 0 ? (
                  <p className="text-sm text-slate-500">No laboratory tests found.</p>
                ) : (
                  <div className="overflow-x-auto">
                    <table className="w-full text-sm">
                      <thead>
                        <tr className="border-b border-slate-200 dark:border-slate-700 text-left text-slate-500">
                          <th className="py-2 pr-3">Code</th>
                          <th className="py-2 pr-3">Name</th>
                          <th className="py-2 pr-3">Department</th>
                          <th className="py-2 pr-3">Specimen</th>
                          <th className="py-2 pr-3">Status</th>
                          <th className="py-2">Actions</th>
                        </tr>
                      </thead>
                      <tbody>
                        {tests.map((t) => (
                          <tr key={t.id} className="border-b border-slate-100 dark:border-slate-800">
                            <td className="py-2 pr-3 font-mono font-semibold">{t.testCode}</td>
                            <td className="py-2 pr-3">{t.testName}</td>
                            <td className="py-2 pr-3 text-xs">{t.department || t.category}</td>
                            <td className="py-2 pr-3 text-xs">{t.specimenType}</td>
                            <td className="py-2 pr-3">
                              {t.active ? (
                                <span className="inline-flex items-center gap-1 text-emerald-700 text-xs font-semibold">
                                  <FaCheckCircle /> Active
                                </span>
                              ) : (
                                <span className="inline-flex items-center gap-1 text-slate-500 text-xs font-semibold">
                                  <FaTimesCircle /> Inactive
                                </span>
                              )}
                            </td>
                            <td className="py-2 flex gap-2">
                              <button
                                onClick={() => inspectTest(t)}
                                className="text-xs text-blue-600 hover:underline font-medium"
                              >
                                Ranges & History
                              </button>
                              <button
                                onClick={async () => {
                                  if (t.active) await deactivateLisTest(t.id);
                                  else await activateLisTest(t.id);
                                  await loadTests();
                                }}
                                className="text-xs text-slate-600 hover:underline"
                              >
                                {t.active ? "Deactivate" : "Activate"}
                              </button>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>

              <div className="card p-5 space-y-4">
                <h2 className="font-bold text-slate-800 dark:text-slate-100 flex items-center gap-2">
                  <FaPlus className="text-emerald-600" /> Add Test Definition
                </h2>
                <form onSubmit={handleCreateTest} className="space-y-3">
                  <input
                    required
                    placeholder="Test Code (e.g. HGB)"
                    value={form.testCode}
                    onChange={(e) => setForm({ ...form, testCode: e.target.value })}
                    className="input-field w-full text-sm"
                  />
                  <input
                    required
                    placeholder="Test Name"
                    value={form.testName}
                    onChange={(e) => setForm({ ...form, testName: e.target.value })}
                    className="input-field w-full text-sm"
                  />
                  <select
                    value={form.department}
                    onChange={(e) => setForm({ ...form, department: e.target.value })}
                    className="input-field w-full text-sm"
                  >
                    {DEPARTMENTS.map((d) => (
                      <option key={d} value={d}>
                        {d}
                      </option>
                    ))}
                  </select>
                  <input
                    required
                    placeholder="Specimen Type"
                    value={form.specimenType}
                    onChange={(e) => setForm({ ...form, specimenType: e.target.value })}
                    className="input-field w-full text-sm"
                  />
                  <input
                    placeholder="Default Unit"
                    value={form.defaultUnit}
                    onChange={(e) => setForm({ ...form, defaultUnit: e.target.value })}
                    className="input-field w-full text-sm"
                  />
                  <label className="flex items-center gap-2 text-xs text-slate-600">
                    <input
                      type="checkbox"
                      checked={form.requiresQc}
                      onChange={(e) => setForm({ ...form, requiresQc: e.target.checked })}
                    />
                    Require active QC before result release
                  </label>
                  <button type="submit" className="btn btn-primary w-full text-sm">
                    Create Test
                  </button>
                </form>
              </div>
            </div>

            {selectedTest && (
              <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
                <div className="card p-5 space-y-3">
                  <h3 className="font-bold text-slate-800 dark:text-slate-100">
                    Versioned Reference Ranges — {selectedTest.testCode}
                  </h3>
                  <form onSubmit={handleCreateRange} className="grid grid-cols-2 gap-2">
                    <select
                      value={rangeForm.sex}
                      onChange={(e) => setRangeForm({ ...rangeForm, sex: e.target.value })}
                      className="input-field text-sm"
                    >
                      <option value="ALL">ALL</option>
                      <option value="MALE">MALE</option>
                      <option value="FEMALE">FEMALE</option>
                    </select>
                    <input
                      required
                      value={rangeForm.unit}
                      onChange={(e) => setRangeForm({ ...rangeForm, unit: e.target.value })}
                      placeholder="Unit"
                      className="input-field text-sm"
                    />
                    <input
                      type="number"
                      step="any"
                      value={rangeForm.lowNormal}
                      onChange={(e) => setRangeForm({ ...rangeForm, lowNormal: e.target.value })}
                      placeholder="Low Normal"
                      className="input-field text-sm"
                    />
                    <input
                      type="number"
                      step="any"
                      value={rangeForm.highNormal}
                      onChange={(e) => setRangeForm({ ...rangeForm, highNormal: e.target.value })}
                      placeholder="High Normal"
                      className="input-field text-sm"
                    />
                    <button type="submit" className="btn btn-primary col-span-2 text-sm">
                      Add Draft Reference Range
                    </button>
                  </form>
                  <div className="space-y-2">
                    {ranges.length === 0 ? (
                      <p className="text-xs text-slate-500">No configured reference ranges (UNAVAILABLE).</p>
                    ) : (
                      ranges.map((r) => (
                        <div key={r.id} className="p-2.5 rounded border border-slate-200 dark:border-slate-700 flex items-center justify-between text-xs">
                          <div>
                            <span className="font-semibold">v{r.rangeVersion}</span> ({r.sex}) — {r.displayText}
                            <span className="ml-2 px-1.5 py-0.5 rounded bg-slate-100 dark:bg-slate-800">{r.governanceStatus}</span>
                          </div>
                          {r.governanceStatus === "DRAFT" && (
                            <button
                              onClick={async () => {
                                await approveReferenceRange(r.id);
                                await inspectTest(selectedTest);
                              }}
                              className="text-emerald-600 font-semibold hover:underline"
                            >
                              Approve
                            </button>
                          )}
                        </div>
                      ))
                    )}
                  </div>
                </div>

                <div className="card p-5 space-y-3">
                  <h3 className="font-bold text-slate-800 dark:text-slate-100 flex items-center gap-2">
                    <FaHistory /> Catalogue Audit History — {selectedTest.testCode}
                  </h3>
                  {history.length === 0 ? (
                    <p className="text-xs text-slate-500">No history entries recorded.</p>
                  ) : (
                    <div className="space-y-2 max-h-60 overflow-y-auto">
                      {history.map((h) => (
                        <div key={h.id} className="p-2 rounded border border-slate-100 dark:border-slate-800 text-xs flex justify-between">
                          <span>
                            <strong>{h.action}</strong> — {h.testName} ({h.specimenType})
                          </span>
                          <span className="text-slate-500">{new Date(h.changedAt).toLocaleString()}</span>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
    </ProtectedRoute>
  );
}
