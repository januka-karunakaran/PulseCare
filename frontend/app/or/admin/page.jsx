'use client';

import { useEffect, useState } from 'react';
import { orService } from '../../../services/orService';

export default function OrAdminPage() {
  const [rooms, setRooms] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let active = true;
    orService.listRooms()
      .then((data) => {
        if (active) setRooms(data?.content || []);
      })
      .catch((err) => {
        if (active) setError(err.message || 'Failed to load operating rooms');
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => { active = false; };
  }, []);

  return (
    <main className="p-6 max-w-5xl mx-auto">
      <h1 className="text-2xl font-semibold mb-4">Operating Theatre Administration</h1>
      {loading && <p className="text-sm text-gray-500">Loading operating rooms...</p>}
      {error && <div role="alert" className="p-3 mb-4 bg-red-50 text-red-700 rounded">{error}</div>}
      {!loading && !error && rooms.length === 0 && (
        <p className="text-sm text-gray-500">No operating rooms configured yet.</p>
      )}
      <div className="grid gap-3">
        {rooms.map((room) => (
          <div key={room.id} className="p-4 border rounded flex justify-between items-center">
            <div>
              <div className="font-medium">{room.roomCode} — {room.name}</div>
              <div className="text-xs text-gray-500">Site: {room.siteId} | Turnover: {room.turnoverMinutesPolicy ?? 0}m</div>
            </div>
            <span className="text-xs px-2 py-1 rounded bg-gray-100">{room.status}</span>
          </div>
        ))}
      </div>
    </main>
  );
}
