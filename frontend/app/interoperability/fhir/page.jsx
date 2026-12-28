"use client";

import { useEffect, useState } from "react";
import ProtectedRoute from "@/app/components/ProtectedRoute";
import Sidebar from "@/app/components/Sidebar";
import Topbar from "@/app/components/Topbar";
import {
  exportPatientFhirBundle,
  getRecentFhirExchanges,
  getRecentFhirValidations,
  getTerminologyStatus,
  importFhirResource,
  validateFhirResource,
} from "@/services/interopService";
import { FaCode, FaDownload, FaUpload } from "react-icons/fa";

export default function InteropFhirPage() {
  const [sourceOrgId, setSourceOrgId] = useState("HOSP-EXT-1");
  const [patientId, setPatientId] = useState("");
  const [idempotencyKey, setIdempotencyKey] = useState("");
  const [jsonText, setJsonText] = useState(
    JSON.stringify(
      {
        resourceType: "Observation",
        id: "ext-obs-1",
        status: "final",
        code: { text: "Heart Rate" },
        subject: { reference: "Patient/pat-1" },
      },
      null,
      2
    )
  );
  const [validationResult, setValidationResult] = useState(null);
  const [exportBundle, setExportBundle] = useState(null);
  const [termStatus, setTermStatus] = useState(null);
  const [exchanges, setExchanges] = useState([]);
  const [validations, setValidations] = useState([]);
  const [error, setError] = useState("");

  const loadData = async () => {
    try {
      const [ts, ex, val] = await Promise.all([
        getTerminologyStatus(),
        getRecentFhirExchanges(),
        getRecentFhirValidations(),
      ]);
      setTermStatus(ts || null);
      setExchanges(ex || []);
      setValidations(val || []);
    } catch (err) {
      setError(err.message || "Failed to load FHIR exchange data");
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const parseJson = () => {
    try {
      return JSON.parse(jsonText);
    } catch {
      throw new Error("Invalid JSON syntax in FHIR payload");
    }
  };

  return (
    <ProtectedRoute allowedRoles={["ADMIN", "DOCTOR", "LAB_TECH"]}>
      <div className="app-container">
        <Sidebar />
        <div className="main-content">
          <Topbar title="FHIR R4 Exchange & Validation" />
          <div className="content-area space-y-6">
            {error && <div className="p-3 rounded bg-red-50 text-red-700 border border-red-200 text-sm">{error}</div>}

            {termStatus && (
              <div className="p-3 rounded bg-amber-50 border border-amber-200 text-xs text-amber-800">
                Terminology Provider: <strong>{termStatus.status}</strong> — {termStatus.message}
              </div>
            )}

            <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
              <div className="card p-5 space-y-3">
                <h2 className="font-bold text-sm flex items-center gap-2"><FaCode className="text-blue-600" /> Validate &amp; Import FHIR R4 Resource</h2>
                <div className="grid grid-cols-1 sm:grid-cols-3 gap-2">
                  <input value={sourceOrgId} onChange={(e) => setSourceOrgId(e.target.value)} placeholder="Source Org ID" className="input-field text-xs" />
                  <input value={patientId} onChange={(e) => setPatientId(e.target.value)} placeholder="Patient ID (optional)" className="input-field text-xs" />
                  <input value={idempotencyKey} onChange={(e) => setIdempotencyKey(e.target.value)} placeholder="Idempotency-Key" className="input-field text-xs" />
                </div>
                <textarea rows={8} value={jsonText} onChange={(e) => setJsonText(e.target.value)} className="input-field w-full font-mono text-xs" />
                <div className="flex gap-2">
                  <button
                    onClick={async () => {
                      try {
                        setError("");
                        const res = await validateFhirResource(parseJson());
                        setValidationResult(res);
                        await loadData();
                      } catch (err) {
                        setError(err.message);
                      }
                    }}
                    className="btn btn-secondary text-sm"
                  >
                    Validate Structure
                  </button>
                  <button
                    onClick={async () => {
                      try {
                        setError("");
                        await importFhirResource(sourceOrgId, patientId, idempotencyKey, parseJson());
                        await loadData();
                      } catch (err) {
                        setError(err.message);
                      }
                    }}
                    className="btn btn-primary text-sm flex items-center gap-1"
                  >
                    <FaUpload /> Import Resource
                  </button>
                </div>
                {validationResult && (
                  <div className="p-3 rounded bg-slate-50 dark:bg-slate-800 text-xs space-y-1">
                    <div>Outcome: <strong>{validationResult.outcome}</strong> ({validationResult.profileVersion})</div>
                    {validationResult.errors?.length > 0 && <div className="text-red-600">Errors: {validationResult.errors.join("; ")}</div>}
                    {validationResult.warnings?.length > 0 && <div className="text-amber-600">Notes: {validationResult.warnings.join("; ")}</div>}
                  </div>
                )}
              </div>

              <div className="card p-5 space-y-3">
                <h2 className="font-bold text-sm flex items-center gap-2"><FaDownload className="text-emerald-600" /> Consent-Gated Patient Export</h2>
                <div className="flex gap-2">
                  <input value={patientId} onChange={(e) => setPatientId(e.target.value)} placeholder="Patient ID..." className="input-field flex-1 text-sm" />
                  <button
                    onClick={async () => {
                      try {
                        setError("");
                        const b = await exportPatientFhirBundle(patientId);
                        setExportBundle(b);
                        await loadData();
                      } catch (err) {
                        setError(err.message);
                      }
                    }}
                    className="btn btn-primary text-sm"
                  >
                    Export Bundle
                  </button>
                </div>
                {exportBundle && (
                  <pre className="p-3 rounded bg-slate-900 text-slate-100 text-xs max-h-60 overflow-auto">
                    {JSON.stringify(exportBundle, null, 2)}
                  </pre>
                )}
              </div>
            </div>

            <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
              <div className="card p-5 space-y-2">
                <h3 className="font-bold text-sm">Recent Exchanges ({exchanges.length})</h3>
                {exchanges.slice(0, 8).map((ex) => (
                  <div key={ex.id} className="text-xs border-b py-1.5 flex justify-between">
                    <span>{ex.direction} <strong>{ex.resourceType}</strong> ({ex.sourceOrganizationId || "INTERNAL"})</span>
                    <span className="badge badge-info">{ex.validationOutcome}</span>
                  </div>
                ))}
              </div>
              <div className="card p-5 space-y-2">
                <h3 className="font-bold text-sm">Recent Validations ({validations.length})</h3>
                {validations.slice(0, 8).map((v) => (
                  <div key={v.id} className="text-xs border-b py-1.5 flex justify-between">
                    <span><strong>{v.resourceType}</strong> ({v.profileVersion})</span>
                    <span className="badge badge-warning">{v.outcome}</span>
                  </div>
                ))}
              </div>
            </div>
          </div>
        </div>
      </div>
    </ProtectedRoute>
  );
}
