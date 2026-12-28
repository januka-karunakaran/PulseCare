"use client";

import { useState } from "react";
import ProtectedRoute from "@/app/components/ProtectedRoute";
import Sidebar from "@/app/components/Sidebar";
import Topbar from "@/app/components/Topbar";
import {
  accessionLisSpecimen,
  assignSpecimenBarcode,
  collectLisSpecimen,
  getOrderSpecimensLis,
  getSpecimenEventsLis,
  lookupSpecimenByBarcode,
  rejectLisSpecimen,
  requestSpecimenRecollection,
} from "@/services/lisService";
import { FaBarcode, FaVial, FaCheckDouble, FaBan, FaRedo, FaHistory } from "react-icons/fa";

const REJECTION_CATEGORIES = [
  "INSUFFICIENT_VOLUME",
  "HEMOLYZED",
  "CLOTTED",
  "MISLABELED",
  "UNLABELED",
  "DAMAGED_CONTAINER",
  "WRONG_CONTAINER",
  "EXPIRED_STABILITY",
  "CONTAMINATED",
  "OTHER_GOVERNED",
];

export default function LabSpecimensPage() {
  const [orderId, setOrderId] = useState("");
  const [barcodeInput, setBarcodeInput] = useState("");
  const [expectedPatientId, setExpectedPatientId] = useState("");
  const [specimens, setSpecimens] = useState([]);
  const [selectedEvents, setSelectedEvents] = useState([]);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [collectForm, setCollectForm] = useState({
    specimenType: "EDTA Whole Blood",
    sourceSite: "Left Antecubital Vein",
    containerType: "Lavender Top",
  });
  const [rejectForm, setRejectForm] = useState({
    specimenId: "",
    rejectionCategory: "HEMOLYZED",
    rejectionReason: "",
  });

  const loadByOrder = async (e) => {
    e?.preventDefault();
    if (!orderId.trim()) return;
    try {
      setError("");
      const list = await getOrderSpecimensLis(orderId.trim());
      setSpecimens(list || []);
    } catch (err) {
      setError(err.message || "Failed to load specimens for order");
    }
  };

  const handleBarcodeLookup = async (e) => {
    e.preventDefault();
    if (!barcodeInput.trim()) return;
    try {
      setError("");
      const spc = await lookupSpecimenByBarcode(barcodeInput.trim(), expectedPatientId.trim());
      setSpecimens([spc]);
      setMessage(`Verified barcode ${spc.barcodeValue} for patient ${spc.patientId}`);
    } catch (err) {
      setError(err.message || "Barcode lookup failed");
    }
  };

  const handleCollect = async (e) => {
    e.preventDefault();
    if (!orderId.trim()) {
      setError("Enter Lab Order ID before collecting a specimen");
      return;
    }
    try {
      setError("");
      const created = await collectLisSpecimen(orderId.trim(), {
        ...collectForm,
        expectedPatientId: expectedPatientId.trim() || null,
      });
      setMessage(`Collected specimen ${created.specimenNumber}`);
      await loadByOrder();
    } catch (err) {
      setError(err.message || "Specimen collection failed");
    }
  };

  const handleReject = async (e) => {
    e.preventDefault();
    if (!rejectForm.specimenId) return;
    try {
      setError("");
      await rejectLisSpecimen(rejectForm.specimenId, {
        rejectionCategory: rejectForm.rejectionCategory,
        rejectionReason: rejectForm.rejectionReason,
      });
      setRejectForm({ ...rejectForm, specimenId: "", rejectionReason: "" });
      setMessage("Specimen rejected with governed category");
      if (orderId.trim()) await loadByOrder();
    } catch (err) {
      setError(err.message || "Specimen rejection failed");
    }
  };

  return (
    <ProtectedRoute allowedRoles={["ADMIN", "LAB_TECH", "DOCTOR"]}>
      <div className="app-container">
        <Sidebar />
        <div className="main-content">
          <Topbar title="Orders, Barcodes & Specimen Tracking" />
          <div className="content-area space-y-6">
            {error && <div className="p-3 rounded bg-red-50 text-red-700 border border-red-200 text-sm">{error}</div>}
            {message && <div className="p-3 rounded bg-emerald-50 text-emerald-700 border border-emerald-200 text-sm">{message}</div>}

            <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
              <form onSubmit={loadByOrder} className="card p-5 space-y-3">
                <h2 className="font-bold text-slate-800 dark:text-slate-100 flex items-center gap-2">
                  <FaVial className="text-blue-600" /> Lookup by Lab Order ID
                </h2>
                <div className="flex gap-2">
                  <input
                    value={orderId}
                    onChange={(e) => setOrderId(e.target.value)}
                    placeholder="Lab Order ID..."
                    className="input-field flex-1 text-sm"
                  />
                  <button type="submit" className="btn btn-primary text-sm">Load Specimens</button>
                </div>
                <input
                  value={expectedPatientId}
                  onChange={(e) => setExpectedPatientId(e.target.value)}
                  placeholder="Optional Expected Patient ID (identity check)"
                  className="input-field w-full text-sm"
                />
              </form>

              <form onSubmit={handleBarcodeLookup} className="card p-5 space-y-3">
                <h2 className="font-bold text-slate-800 dark:text-slate-100 flex items-center gap-2">
                  <FaBarcode className="text-indigo-600" /> Barcode Scan / Lookup
                </h2>
                <div className="flex gap-2">
                  <input
                    value={barcodeInput}
                    onChange={(e) => setBarcodeInput(e.target.value)}
                    placeholder="Scan or enter BC-..."
                    className="input-field flex-1 text-sm font-mono"
                  />
                  <button type="submit" className="btn btn-secondary text-sm">Verify Barcode</button>
                </div>
              </form>
            </div>

            <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
              <div className="lg:col-span-2 card p-5 space-y-4">
                <h2 className="font-bold text-slate-800 dark:text-slate-100">Tracked Specimens</h2>
                {specimens.length === 0 ? (
                  <p className="text-sm text-slate-500">Search by Order ID or Barcode to inspect specimens.</p>
                ) : (
                  <div className="space-y-3">
                    {specimens.map((s) => (
                      <div key={s.id} className="p-3 rounded-lg border border-slate-200 dark:border-slate-700 space-y-2">
                        <div className="flex flex-wrap items-center justify-between gap-2">
                          <div>
                            <span className="font-mono font-bold text-sm">{s.specimenNumber}</span>
                            <span className="ml-2 text-xs text-slate-500">{s.specimenType}</span>
                            {s.barcodeValue && <span className="ml-2 px-2 py-0.5 rounded bg-indigo-50 text-indigo-700 font-mono text-xs">{s.barcodeValue}</span>}
                            {s.accessionNumber && <span className="ml-2 px-2 py-0.5 rounded bg-emerald-50 text-emerald-700 font-mono text-xs">{s.accessionNumber}</span>}
                          </div>
                          <span className="badge badge-info text-xs">{s.collectionStatus}</span>
                        </div>
                        {s.replacedSpecimenId && (
                          <div className="text-xs text-amber-700">Replacement for rejected specimen ID: {s.replacedSpecimenId}</div>
                        )}
                        <div className="flex flex-wrap gap-2 pt-1">
                          {!s.barcodeValue && (
                            <button
                              onClick={async () => {
                                await assignSpecimenBarcode(s.id);
                                setMessage("Barcode generated");
                                if (orderId.trim()) await loadByOrder();
                              }}
                              className="btn btn-xs btn-outline flex items-center gap-1"
                            >
                              <FaBarcode /> Generate Barcode
                            </button>
                          )}
                          {(s.collectionStatus === "COLLECTED" || s.collectionStatus === "RECEIVED") && (
                            <button
                              onClick={async () => {
                                await accessionLisSpecimen(s.id);
                                setMessage("Specimen accessioned");
                                if (orderId.trim()) await loadByOrder();
                              }}
                              className="btn btn-xs btn-primary flex items-center gap-1"
                            >
                              <FaCheckDouble /> Accession
                            </button>
                          )}
                          {s.collectionStatus !== "REJECTED" && s.collectionStatus !== "COMPLETED" && (
                            <button
                              onClick={() => setRejectForm({ ...rejectForm, specimenId: s.id })}
                              className="btn btn-xs btn-danger flex items-center gap-1"
                            >
                              <FaBan /> Reject
                            </button>
                          )}
                          {s.collectionStatus === "REJECTED" && !s.replacementSpecimenId && (
                            <button
                              onClick={async () => {
                                await requestSpecimenRecollection(s.id, "Recollection requested from UI");
                                setMessage("Recollection request created");
                              }}
                              className="btn btn-xs btn-warning flex items-center gap-1"
                            >
                              <FaRedo /> Request Recollection
                            </button>
                          )}
                          <button
                            onClick={async () => {
                              const evts = await getSpecimenEventsLis(s.id);
                              setSelectedEvents(evts || []);
                            }}
                            className="btn btn-xs btn-secondary flex items-center gap-1"
                          >
                            <FaHistory /> History
                          </button>
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </div>

              <div className="space-y-6">
                <form onSubmit={handleCollect} className="card p-5 space-y-3">
                  <h3 className="font-bold text-slate-800 dark:text-slate-100 text-sm">Collect New Specimen</h3>
                  <input
                    required
                    value={collectForm.specimenType}
                    onChange={(e) => setCollectForm({ ...collectForm, specimenType: e.target.value })}
                    placeholder="Specimen Type"
                    className="input-field w-full text-sm"
                  />
                  <input
                    value={collectForm.sourceSite}
                    onChange={(e) => setCollectForm({ ...collectForm, sourceSite: e.target.value })}
                    placeholder="Source Site"
                    className="input-field w-full text-sm"
                  />
                  <input
                    value={collectForm.containerType}
                    onChange={(e) => setCollectForm({ ...collectForm, containerType: e.target.value })}
                    placeholder="Container Type"
                    className="input-field w-full text-sm"
                  />
                  <button type="submit" className="btn btn-primary w-full text-sm">Record Collection</button>
                </form>

                {rejectForm.specimenId && (
                  <form onSubmit={handleReject} className="card p-5 space-y-3 border-red-300">
                    <h3 className="font-bold text-red-700 text-sm">Reject Specimen</h3>
                    <select
                      value={rejectForm.rejectionCategory}
                      onChange={(e) => setRejectForm({ ...rejectForm, rejectionCategory: e.target.value })}
                      className="input-field w-full text-sm"
                    >
                      {REJECTION_CATEGORIES.map((c) => (
                        <option key={c} value={c}>{c}</option>
                      ))}
                    </select>
                    <textarea
                      required
                      value={rejectForm.rejectionReason}
                      onChange={(e) => setRejectForm({ ...rejectForm, rejectionReason: e.target.value })}
                      placeholder="Mandatory rejection reason..."
                      className="input-field w-full text-sm"
                    />
                    <button type="submit" className="btn btn-danger w-full text-sm">Confirm Rejection</button>
                  </form>
                )}
              </div>
            </div>

            {selectedEvents.length > 0 && (
              <div className="card p-5 space-y-2">
                <h3 className="font-bold text-sm">Specimen Status History</h3>
                {selectedEvents.map((ev) => (
                  <div key={ev.id} className="text-xs flex justify-between border-b border-slate-100 dark:border-slate-800 py-1.5">
                    <span>
                      <strong>{ev.fromStatus || "NEW"} → {ev.toStatus}</strong> — {ev.notes}
                    </span>
                    <span className="text-slate-500">{new Date(ev.occurredAt).toLocaleString()}</span>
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
