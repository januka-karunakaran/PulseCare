"use client";

import { useState } from "react";
import { createClinicalNoteDraft } from "../../../services/ehrService";

export default function EhrClinicianWorkspacePage() {
  const [patientId, setPatientId] = useState("");
  const [encounterId, setEncounterId] = useState("");
  const [noteType, setNoteType] = useState("PROGRESS");
  const [content, setContent] = useState("");
  const [statusMessage, setStatusMessage] = useState(null);
  const [error, setError] = useState(null);

  async function handleCreateDraft(e) {
    e.preventDefault();
    setError(null);
    setStatusMessage(null);
    try {
      const created = await createClinicalNoteDraft({
        patientId,
        encounterId,
        noteType,
        content,
      });
      setStatusMessage(`Draft note created (${created?.id || "DRAFT"})`);
    } catch (err) {
      setError(err?.message || "Failed to create clinical note draft");
    }
  }

  return (
    <main className="p-6 max-w-3xl mx-auto space-y-6">
      <header>
        <h1 className="text-2xl font-semibold">EHR Clinician Workspace</h1>
        <p className="text-sm text-gray-600">
          Author clinical note drafts. Signed notes are immutable; corrections require append-only addenda.
        </p>
      </header>

      <form onSubmit={handleCreateDraft} className="space-y-4 border rounded p-4">
        <div>
          <label className="block text-sm font-medium mb-1">Patient ID</label>
          <input
            type="text"
            value={patientId}
            onChange={(e) => setPatientId(e.target.value)}
            required
            className="w-full border rounded px-3 py-2 text-sm"
            placeholder="PAT-001"
          />
        </div>
        <div>
          <label className="block text-sm font-medium mb-1">Encounter ID</label>
          <input
            type="text"
            value={encounterId}
            onChange={(e) => setEncounterId(e.target.value)}
            required
            className="w-full border rounded px-3 py-2 text-sm"
            placeholder="ENC-001"
          />
        </div>
        <div>
          <label className="block text-sm font-medium mb-1">Note Type</label>
          <select
            value={noteType}
            onChange={(e) => setNoteType(e.target.value)}
            className="w-full border rounded px-3 py-2 text-sm"
          >
            <option value="PROGRESS">Progress Note</option>
            <option value="CONSULT">Consultation Note</option>
            <option value="DISCHARGE">Discharge Summary</option>
          </select>
        </div>
        <div>
          <label className="block text-sm font-medium mb-1">Clinical Narrative</label>
          <textarea
            value={content}
            onChange={(e) => setContent(e.target.value)}
            required
            rows={5}
            className="w-full border rounded px-3 py-2 text-sm"
            placeholder="Enter objective findings and plan..."
          />
        </div>
        <button
          type="submit"
          className="px-4 py-2 rounded bg-blue-600 text-white text-sm font-medium"
        >
          Save Draft Note
        </button>
      </form>

      {statusMessage && (
        <div className="p-3 rounded bg-green-50 text-green-800 text-sm">{statusMessage}</div>
      )}
      {error && <div className="p-3 rounded bg-red-50 text-red-800 text-sm">{error}</div>}
    </main>
  );
}
