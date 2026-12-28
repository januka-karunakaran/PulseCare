"use client";

import { useEffect, useState } from "react";
import ProtectedRoute from "@/app/components/ProtectedRoute";
import Sidebar from "@/app/components/Sidebar";
import Topbar from "@/app/components/Topbar";
import {
  getDeadLetters,
  getHl7Status,
  getRecentConsentDecisions,
  getRecentHl7Messages,
  ingestInboundHl7,
  parseHl7Message,
  replayDeadLetter,
} from "@/services/interopService";
import { FaNetworkWired, FaRedo, FaShieldAlt } from "react-icons/fa";

export default function InteropHl7OpsPage() {
  const [hl7Status, setHl7Status] = useState(null);
  const [deadLetters, setDeadLetters] = useState([]);
  const [consents, setConsents] = useState([]);
  const [messages, setMessages] = useState([]);
  const [sourceOrgId, setSourceOrgId] = useState("HOSP-EXT-1");
  const [rawHl7, setRawHl7] = useState(
    "MSH|^~\\&|EXT_LIS|PARTNER|PULSECARE|MAIN|202612281000||ORU^R01|MSG100|P|2.5.1\nPID|1||PAT-1\nOBX|1|NM|718-7||13.9|g/dL"
  );
  const [parsed, setParsed] = useState(null);
  const [error, setError] = useState("");

  const loadAll = async () => {
    try {
      setError("");
      const [st, dl, cs, msgs] = await Promise.all([
        getHl7Status(),
        getDeadLetters(),
        getRecentConsentDecisions().catch(() => []),
        getRecentHl7Messages(),
      ]);
      setHl7Status(st || null);
      setDeadLetters(dl || []);
      setConsents(cs || []);
      setMessages(msgs || []);
    } catch (err) {
      setError(err.message || "Failed to load HL7 & operations data");
    }
  };

  useEffect(() => {
    loadAll();
  }, []);

  return (
    <ProtectedRoute allowedRoles={["ADMIN", "DOCTOR", "LAB_TECH"]}>
      <div className="app-container">
        <Sidebar />
        <div className="main-content">
          <Topbar title="HL7 Processing, Dead-Letter Recovery & Consent" />
          <div className="content-area space-y-6">
            {error && <div className="p-3 rounded bg-red-50 text-red-700 border border-red-200 text-sm">{error}</div>}

            {hl7Status && (
              <div className="card p-4 text-xs space-y-1">
                <div className="font-bold text-sm flex items-center gap-2">
                  <FaNetworkWired className="text-indigo-600" /> HL7 Transport Gateway:{" "}
                  <span className="badge badge-warning">{hl7Status.status}</span>
                </div>
                <div>Supported Version: <strong>{hl7Status.supportedHl7Version}</strong> | Profiles: {(hl7Status.supportedMessageProfiles || []).join(", ")}</div>
                <div className="text-slate-500">{hl7Status.message}</div>
              </div>
            )}

            <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
              <div className="card p-5 space-y-3">
                <h2 className="font-bold text-sm">HL7 v2 Parser &amp; Inbound Ingestion</h2>
                <input value={sourceOrgId} onChange={(e) => setSourceOrgId(e.target.value)} placeholder="Source Org ID" className="input-field w-full text-xs" />
                <textarea rows={5} value={rawHl7} onChange={(e) => setRawHl7(e.target.value)} className="input-field w-full font-mono text-xs" />
                <div className="flex gap-2">
                  <button
                    onClick={async () => {
                      const p = await parseHl7Message(rawHl7);
                      setParsed(p);
                    }}
                    className="btn btn-secondary text-sm"
                  >
                    Parse &amp; Validate
                  </button>
                  <button
                    onClick={async () => {
                      await ingestInboundHl7(sourceOrgId, rawHl7);
                      await loadAll();
                    }}
                    className="btn btn-primary text-sm"
                  >
                    Process Inbound
                  </button>
                </div>
                {parsed && (
                  <div className="p-2.5 rounded bg-slate-50 dark:bg-slate-800 text-xs">
                    Valid: <strong>{String(parsed.valid)}</strong> | Type: {parsed.messageType} | Control ID: {parsed.messageControlId}
                    {parsed.errors?.length > 0 && <div className="text-red-600 mt-1">{parsed.errors.join("; ")}</div>}
                  </div>
                )}
              </div>

              <div className="card p-5 space-y-3">
                <h2 className="font-bold text-sm flex items-center gap-2"><FaRedo className="text-red-600" /> Active Dead-Letter Queue ({deadLetters.length})</h2>
                {deadLetters.length === 0 ? (
                  <p className="text-xs text-slate-500">No active dead-lettered messages.</p>
                ) : (
                  <div className="space-y-2">
                    {deadLetters.map((dl) => (
                      <div key={dl.id} className="p-2.5 rounded border text-xs flex justify-between items-center">
                        <div>
                          <strong>{dl.correlationId}</strong> ({dl.standard} / {dl.resourceType}) — {dl.errorMessage}
                        </div>
                        <button
                          onClick={async () => {
                            try {
                              await replayDeadLetter(dl.id);
                              await loadAll();
                            } catch (err) {
                              setError(err.message);
                            }
                          }}
                          className="btn btn-xs btn-primary"
                        >
                          Replay
                        </button>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>

            <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
              <div className="card p-5 space-y-2">
                <h3 className="font-bold text-sm">Recent HL7 Messages ({messages.length})</h3>
                {messages.slice(0, 8).map((m) => (
                  <div key={m.id} className="text-xs border-b py-1.5 flex justify-between">
                    <span>{m.direction} <strong>{m.messageType}</strong> ({m.messageControlId})</span>
                    <span className="badge badge-info">{m.status}</span>
                  </div>
                ))}
              </div>
              <div className="card p-5 space-y-2">
                <h3 className="font-bold text-sm flex items-center gap-2"><FaShieldAlt className="text-emerald-600" /> Recent Consent Decisions ({consents.length})</h3>
                {consents.slice(0, 8).map((c) => (
                  <div key={c.id} className="text-xs border-b py-1.5 flex justify-between">
                    <span>Patient {c.patientId} ({c.purpose}) — {c.basis}</span>
                    <span className={`badge ${c.permitted ? "badge-success" : "badge-danger"}`}>
                      {c.permitted ? "PERMITTED" : "DENIED"}
                    </span>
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
