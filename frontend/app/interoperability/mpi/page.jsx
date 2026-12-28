"use client";

import { useEffect, useState } from "react";
import ProtectedRoute from "@/app/components/ProtectedRoute";
import Sidebar from "@/app/components/Sidebar";
import Topbar from "@/app/components/Topbar";
import {
  approvePatientMerge,
  findMpiCandidates,
  getPendingMergeRequests,
  getPendingMpiCandidates,
  requestPatientMerge,
  reviewMpiCandidate,
  scanDuplicatePatients,
} from "@/services/interopService";
import { FaUserCheck, FaSearch, FaCodeBranch } from "react-icons/fa";

export default function InteropMpiPage() {
  const [candidates, setCandidates] = useState([]);
  const [merges, setMerges] = useState([]);
  const [error, setError] = useState("");
  const [matchForm, setMatchForm] = useState({ fullName: "", phone: "", identifierSystem: "", identifierValue: "" });
  const [mergeForm, setMergeForm] = useState({ survivingPatientId: "", sourcePatientId: "", reason: "" });

  const loadAll = async () => {
    try {
      setError("");
      const [c, m] = await Promise.all([getPendingMpiCandidates(), getPendingMergeRequests()]);
      setCandidates(c || []);
      setMerges(m || []);
    } catch (err) {
      setError(err.message || "Failed to load MPI queue");
    }
  };

  useEffect(() => {
    loadAll();
  }, []);

  return (
    <ProtectedRoute allowedRoles={["ADMIN", "DOCTOR"]}>
      <div className="app-container">
        <Sidebar />
        <div className="main-content">
          <Topbar title="MPI Patient Identity & Merge Governance" />
          <div className="content-area space-y-6">
            {error && <div className="p-3 rounded bg-red-50 text-red-700 border border-red-200 text-sm">{error}</div>}

            <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
              <form
                onSubmit={async (e) => {
                  e.preventDefault();
                  try {
                    await findMpiCandidates(matchForm);
                    await loadAll();
                  } catch (err) {
                    setError(err.message);
                  }
                }}
                className="card p-5 space-y-2.5"
              >
                <div className="flex justify-between items-center">
                  <h2 className="font-bold text-sm flex items-center gap-2"><FaSearch className="text-blue-600" /> Find Match Candidates</h2>
                  <button
                    type="button"
                    onClick={async () => {
                      await scanDuplicatePatients();
                      await loadAll();
                    }}
                    className="btn btn-xs btn-secondary"
                  >
                    Scan Duplicates
                  </button>
                </div>
                <input placeholder="Full Name" value={matchForm.fullName} onChange={(e) => setMatchForm({ ...matchForm, fullName: e.target.value })} className="input-field w-full text-sm" />
                <input placeholder="Phone" value={matchForm.phone} onChange={(e) => setMatchForm({ ...matchForm, phone: e.target.value })} className="input-field w-full text-sm" />
                <div className="grid grid-cols-2 gap-2">
                  <input placeholder="Identifier System" value={matchForm.identifierSystem} onChange={(e) => setMatchForm({ ...matchForm, identifierSystem: e.target.value })} className="input-field text-sm" />
                  <input placeholder="Identifier Value" value={matchForm.identifierValue} onChange={(e) => setMatchForm({ ...matchForm, identifierValue: e.target.value })} className="input-field text-sm" />
                </div>
                <button type="submit" className="btn btn-primary w-full text-sm">Run Explainable Match</button>
              </form>

              <form
                onSubmit={async (e) => {
                  e.preventDefault();
                  try {
                    await requestPatientMerge(mergeForm.survivingPatientId, mergeForm.sourcePatientId, mergeForm.reason);
                    setMergeForm({ survivingPatientId: "", sourcePatientId: "", reason: "" });
                    await loadAll();
                  } catch (err) {
                    setError(err.message);
                  }
                }}
                className="card p-5 space-y-2.5"
              >
                <h2 className="font-bold text-sm flex items-center gap-2"><FaCodeBranch className="text-amber-600" /> Request Governed Identity Merge</h2>
                <input required placeholder="Surviving Patient ID" value={mergeForm.survivingPatientId} onChange={(e) => setMergeForm({ ...mergeForm, survivingPatientId: e.target.value })} className="input-field w-full text-sm" />
                <input required placeholder="Source Patient ID (to merge)" value={mergeForm.sourcePatientId} onChange={(e) => setMergeForm({ ...mergeForm, sourcePatientId: e.target.value })} className="input-field w-full text-sm" />
                <input required placeholder="Clinical / Administrative Justification" value={mergeForm.reason} onChange={(e) => setMergeForm({ ...mergeForm, reason: e.target.value })} className="input-field w-full text-sm" />
                <button type="submit" className="btn btn-primary w-full text-sm">Submit Merge Request</button>
              </form>
            </div>

            <div className="card p-5 space-y-3">
              <h2 className="font-bold text-sm flex items-center gap-2"><FaUserCheck className="text-emerald-600" /> Pending MPI Match Candidates ({candidates.length})</h2>
              {candidates.length === 0 ? (
                <p className="text-xs text-slate-500">No pending match candidates.</p>
              ) : (
                <div className="space-y-2">
                  {candidates.map((c) => (
                    <div key={c.id} className="p-3 rounded border text-xs flex flex-wrap justify-between items-center gap-2">
                      <div>
                        <strong>Patient {c.candidatePatientId}</strong>
                        {c.secondaryPatientId && <span> ↔ {c.secondaryPatientId}</span>}
                        <span className="ml-2">Score: <strong>{Math.round(c.matchScore * 100)}%</strong></span>
                        <span className="ml-2 text-slate-500">Evidence: {(c.matchingEvidence || []).join(", ")}</span>
                      </div>
                      <div className="flex gap-2">
                        <button
                          onClick={async () => {
                            await reviewMpiCandidate(c.id, true, "Confirmed via MPI Review UI");
                            await loadAll();
                          }}
                          className="btn btn-xs btn-primary"
                        >
                          Confirm Match
                        </button>
                        <button
                          onClick={async () => {
                            await reviewMpiCandidate(c.id, false, "Rejected via MPI Review UI");
                            await loadAll();
                          }}
                          className="btn btn-xs btn-danger"
                        >
                          Reject
                        </button>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>

            {merges.length > 0 && (
              <div className="card p-5 space-y-2">
                <h3 className="font-bold text-sm">Pending Identity Merge Approvals</h3>
                {merges.map((m) => (
                  <div key={m.id} className="p-2.5 rounded border text-xs flex justify-between items-center">
                    <span>Merge <strong>{m.sourcePatientId}</strong> → <strong>{m.survivingPatientId}</strong> ({m.reason})</span>
                    <button
                      onClick={async () => {
                        try {
                          await approvePatientMerge(m.id);
                          await loadAll();
                        } catch (err) {
                          setError(err.message);
                        }
                      }}
                      className="btn btn-xs btn-primary"
                    >
                      Admin Approve
                    </button>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      </div>
    </ProtectedRoute>
  );
}
