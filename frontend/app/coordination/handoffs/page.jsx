"use client";

import { useState, useEffect } from "react";
import { getPendingHandoffs, acknowledgeHandoff } from "@/services/coordinationService";

export default function ClinicalHandoffsPage() {
  const [handoffs, setHandoffs] = useState([]);
  const [loading, setLoading] = useState(true);

  const loadHandoffs = async () => {
    try {
      setLoading(true);
      const res = await getPendingHandoffs();
      if (res.success && res.data) {
        setHandoffs(res.data.content || []);
      }
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadHandoffs();
  }, []);

  const handleAck = async (id) => {
    const notes = prompt("Acknowledgment notes (optional):");
    await acknowledgeHandoff(id, notes || "Reviewed and accepted");
    loadHandoffs();
  };

  return (
    <div className="p-6 space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-gray-900">SBAR Clinical Handoffs</h1>
        <p className="text-sm text-gray-500">Review and acknowledge incoming shift handoffs</p>
      </div>

      {loading ? (
        <div className="p-8 text-center text-gray-400">Loading handoffs...</div>
      ) : handoffs.length === 0 ? (
        <div className="p-8 text-center bg-white rounded-lg border border-gray-200 text-gray-400">
          No pending handoffs to acknowledge.
        </div>
      ) : (
        <div className="space-y-4">
          {handoffs.map((h) => (
            <div key={h.id} className="bg-white p-5 rounded-lg border border-gray-200 shadow-sm space-y-3">
              <div className="flex justify-between items-center">
                <div className="text-sm font-bold text-gray-900">
                  From: {h.fromUserName} ({h.department})
                </div>
                <button
                  onClick={() => handleAck(h.id)}
                  className="px-3 py-1 bg-emerald-600 text-white rounded-md text-xs font-medium hover:bg-emerald-700"
                >
                  Acknowledge Handoff
                </button>
              </div>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-3 text-sm">
                <div><span className="font-semibold">Situation:</span> {h.situation}</div>
                <div><span className="font-semibold">Background:</span> {h.background}</div>
                <div><span className="font-semibold">Assessment:</span> {h.assessment}</div>
                <div><span className="font-semibold">Recommendation:</span> {h.recommendation}</div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
