"use client";

import { useEffect, useState } from "react";
import ProtectedRoute from "@/app/components/ProtectedRoute";
import Sidebar from "@/app/components/Sidebar";
import Topbar from "@/app/components/Topbar";
import {
  acknowledgeCriticalAlert,
  approveQcRun,
  getAnalyzerStatus,
  getLisTatSummary,
  getOpenCriticalAlerts,
  getRecentAnalyzerMessages,
  getRecentQcRuns,
  recordQcRun,
} from "@/services/lisService";
import { FaExclamationTriangle, FaShieldAlt, FaMicrochip, FaClock } from "react-icons/fa";

export default function LabCriticalQcPage() {
  const [alerts, setAlerts] = useState([]);
  const [qcRuns, setQcRuns] = useState([]);
  const [analyzerStatus, setAnalyzerStatus] = useState(null);
  const [analyzerMessages, setAnalyzerMessages] = useState([]);
  const [tat, setTat] = useState(null);
  const [error, setError] = useState("");
  const [qcForm, setQcForm] = useState({
    testCode: "",
    instrumentId: "",
    controlMaterialLot: "",
    measuredValue: "",
    unit: "",
    acceptableMin: "",
    acceptableMax: "",
  });

  const loadAll = async () => {
    try {
      setError("");
      const [a, q, st, msgs, t] = await Promise.all([
        getOpenCriticalAlerts(),
        getRecentQcRuns(),
        getAnalyzerStatus(),
        getRecentAnalyzerMessages(),
        getLisTatSummary(),
      ]);
      setAlerts(a || []);
      setQcRuns(q || []);
      setAnalyzerStatus(st || null);
      setAnalyzerMessages(msgs || []);
      setTat(t || null);
    } catch (err) {
      setError(err.message || "Failed to load LIS monitoring data");
    }
  };

  useEffect(() => {
    loadAll();
  }, []);

  const handleRecordQc = async (e) => {
    e.preventDefault();
    try {
      setError("");
      await recordQcRun({
        ...qcForm,
        measuredValue: Number(qcForm.measuredValue),
        acceptableMin: Number(qcForm.acceptableMin),
        acceptableMax: Number(qcForm.acceptableMax),
      });
      setQcForm({
        testCode: "",
        instrumentId: "",
        controlMaterialLot: "",
        measuredValue: "",
        unit: "",
        acceptableMin: "",
        acceptableMax: "",
      });
      await loadAll();
    } catch (err) {
      setError(err.message || "Failed to record QC run");
    }
  };

  return (
    <ProtectedRoute allowedRoles={["ADMIN", "LAB_TECH", "DOCTOR"]}>
      <div className="app-container">
        <Sidebar />
        <div className="main-content">
          <Topbar title="Critical Results, Quality Control & Analyzer Health" />
          <div className="content-area space-y-6">
            {error && <div className="p-3 rounded bg-red-50 text-red-700 border border-red-200 text-sm">{error}</div>}

            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div className="card p-5 space-y-2">
                <h2 className="font-bold text-slate-800 dark:text-slate-100 flex items-center gap-2">
                  <FaMicrochip className="text-indigo-600" /> Analyzer Integration Status
                </h2>
                {analyzerStatus ? (
                  <div className="text-sm space-y-1">
                    <div>
                      State:{" "}
                      <span className={`badge ${analyzerStatus.configured ? "badge-success" : "badge-warning"}`}>
                        {analyzerStatus.status}
                      </span>
                    </div>
                    <div className="text-xs text-slate-500">{analyzerStatus.protocol}</div>
                    <div className="text-xs text-slate-600">{analyzerStatus.message}</div>
                  </div>
                ) : (
                  <p className="text-xs text-slate-500">Loading analyzer status...</p>
                )}
              </div>

              <div className="card p-5 space-y-2">
                <h2 className="font-bold text-slate-800 dark:text-slate-100 flex items-center gap-2">
                  <FaClock className="text-blue-600" /> Laboratory Turnaround Time (TAT)
                </h2>
                {tat ? (
                  <div className="grid grid-cols-3 gap-2 text-center pt-1">
                    <div className="p-2 rounded bg-slate-50 dark:bg-slate-800">
                      <div className="text-xs text-slate-500">Evaluated</div>
                      <div className="font-bold text-lg">{tat.totalOrdersEvaluated}</div>
                    </div>
                    <div className="p-2 rounded bg-slate-50 dark:bg-slate-800">
                      <div className="text-xs text-slate-500">Complete</div>
                      <div className="font-bold text-lg">{tat.ordersWithCompleteTimestamps}</div>
                    </div>
                    <div className="p-2 rounded bg-slate-50 dark:bg-slate-800">
                      <div className="text-xs text-slate-500">Avg TAT</div>
                      <div className="font-bold text-lg">
                        {tat.averageTotalTatMinutes != null ? `${Math.round(tat.averageTotalTatMinutes)}m` : "N/A"}
                      </div>
                    </div>
                  </div>
                ) : (
                  <p className="text-xs text-slate-500">Loading TAT metrics...</p>
                )}
              </div>
            </div>

            <div className="card p-5 space-y-3">
              <h2 className="font-bold text-slate-800 dark:text-slate-100 flex items-center gap-2">
                <FaExclamationTriangle className="text-red-600" /> Unresolved Critical Result Alerts
              </h2>
              {alerts.length === 0 ? (
                <p className="text-sm text-slate-500">No open critical result alerts.</p>
              ) : (
                <div className="space-y-2">
                  {alerts.map((a) => (
                    <div key={a.id} className="p-3 rounded border border-red-200 bg-red-50/40 flex flex-wrap items-center justify-between gap-2 text-sm">
                      <div>
                        <span className="font-bold">{a.testCode}</span>: {a.measuredValue} {a.unit}{" "}
                        <span className="text-xs text-slate-500">(Rule v{a.ruleVersion}, Patient {a.patientId})</span>
                        <span className="ml-2 badge badge-danger text-xs">{a.status}</span>
                      </div>
                      <button
                        onClick={async () => {
                          await acknowledgeCriticalAlert(a.id, "Acknowledged in Critical Alerts dashboard");
                          await loadAll();
                        }}
                        className="btn btn-xs btn-primary"
                      >
                        Acknowledge
                      </button>
                    </div>
                  ))}
                </div>
              )}
            </div>

            <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
              <form onSubmit={handleRecordQc} className="card p-5 space-y-2.5">
                <h3 className="font-bold text-sm flex items-center gap-2">
                  <FaShieldAlt className="text-emerald-600" /> Record Quality Control Run
                </h3>
                <input required value={qcForm.testCode} onChange={(e) => setQcForm({ ...qcForm, testCode: e.target.value })} placeholder="Test Code" className="input-field w-full text-sm" />
                <input required value={qcForm.instrumentId} onChange={(e) => setQcForm({ ...qcForm, instrumentId: e.target.value })} placeholder="Instrument ID" className="input-field w-full text-sm" />
                <input required value={qcForm.controlMaterialLot} onChange={(e) => setQcForm({ ...qcForm, controlMaterialLot: e.target.value })} placeholder="Control Lot" className="input-field w-full text-sm" />
                <div className="grid grid-cols-2 gap-2">
                  <input required type="number" step="any" value={qcForm.measuredValue} onChange={(e) => setQcForm({ ...qcForm, measuredValue: e.target.value })} placeholder="Measured" className="input-field text-sm" />
                  <input required value={qcForm.unit} onChange={(e) => setQcForm({ ...qcForm, unit: e.target.value })} placeholder="Unit" className="input-field text-sm" />
                  <input required type="number" step="any" value={qcForm.acceptableMin} onChange={(e) => setQcForm({ ...qcForm, acceptableMin: e.target.value })} placeholder="Min" className="input-field text-sm" />
                  <input required type="number" step="any" value={qcForm.acceptableMax} onChange={(e) => setQcForm({ ...qcForm, acceptableMax: e.target.value })} placeholder="Max" className="input-field text-sm" />
                </div>
                <button type="submit" className="btn btn-primary w-full text-sm">Record QC Run</button>
              </form>

              <div className="lg:col-span-2 card p-5 space-y-3">
                <h3 className="font-bold text-sm">Recent Quality Control Runs</h3>
                {qcRuns.length === 0 ? (
                  <p className="text-xs text-slate-500">No QC runs recorded.</p>
                ) : (
                  <div className="space-y-2">
                    {qcRuns.map((q) => (
                      <div key={q.id} className="p-2.5 rounded border border-slate-200 dark:border-slate-700 flex items-center justify-between text-xs">
                        <div>
                          <span className="font-bold">{q.testCode}</span> ({q.instrumentId}) — {q.measuredValue} {q.unit}{" "}
                          [{q.acceptableMin}..{q.acceptableMax}]
                          <span className="ml-2 badge badge-info">{q.qcStatus}</span>
                        </div>
                        {q.qcStatus === "PENDING" && (
                          <button
                            onClick={async () => {
                              await approveQcRun(q.id);
                              await loadAll();
                            }}
                            className="text-emerald-600 font-semibold hover:underline"
                          >
                            Approve QC
                          </button>
                        )}
                      </div>
                    ))}
                  </div>
                )}

                {analyzerMessages.length > 0 && (
                  <div className="pt-3 border-t">
                    <div className="font-bold text-xs mb-1">Recent Analyzer Messages</div>
                    {analyzerMessages.slice(0, 5).map((m) => (
                      <div key={m.id} className="text-xs text-slate-600 flex justify-between py-0.5">
                        <span>{m.messageControlId} ({m.testCode}) — {m.processingState}</span>
                        <span>{m.specimenBarcode}</span>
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
