"use client";

import { useEffect, useState } from "react";
import ProtectedRoute from "@/app/components/ProtectedRoute";
import SilentLogin from "@/app/components/SilentLogin";
import PatientAppShell from "@/app/components/mobile/PatientAppShell";
import PushOptInCard from "@/app/components/mobile/PushOptInCard";
import { MobileContainer, MobileSkeleton } from "@/app/components/mobile/MobilePrimitives";
import { getReminders, addReminder, toggleReminder, deleteReminder } from "@/services/reminderService";
import { getUser } from "@/utils/auth";
import { FaBell, FaPlus, FaTrash, FaCapsules, FaToggleOn, FaToggleOff, FaShieldAlt } from "react-icons/fa";

export default function RemindersPage() {
  const user = getUser();
  const [reminders, setReminders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [newReminder, setNewReminder] = useState({
    medicineName: "",
    times: "",
    startDate: new Date().toISOString().split('T')[0],
    endDate: "",
    notifyEmail: true,
    notifySMS: false
  });

  useEffect(() => {
    loadReminders();
  }, [user?.userId]);

  const loadReminders = async () => {
    if (!user?.userId) return;
    try {
      const data = await getReminders(user.userId);
      setReminders(data);
    } catch (err) {
      setError("Failed to load reminders.");
    } finally {
      setLoading(false);
    }
  };

  const handleAddReminder = async (e) => {
    e.preventDefault();
    try {
      const timesArray = newReminder.times.split(",").map(t => t.trim());
      await addReminder({
        ...newReminder,
        patientId: user.userId,
        times: timesArray,
        isActive: true
      });
      loadReminders();
      setNewReminder({ medicineName: "", times: "", startDate: new Date().toISOString().split('T')[0], endDate: "", notifyEmail: true, notifySMS: false });
    } catch (err) {
      setError("Failed to add reminder.");
    }
  };

  const handleToggle = async (id) => {
    try {
      await toggleReminder(id);
      loadReminders();
    } catch (err) {
      setError("Failed to toggle reminder.");
    }
  };

  const handleDelete = async (id) => {
    try {
      await deleteReminder(id);
      loadReminders();
    } catch (err) {
      setError("Failed to delete reminder.");
    }
  };

  if (loading) {
    return (
      <ProtectedRoute allowedRoles={["PATIENT"]}>
        <SilentLogin />
        <PatientAppShell title="Medicine Reminders" subtitle="Never miss a dose. Set up your personalized reminders.">
          <MobileContainer>
            <MobileSkeleton lines={4} />
          </MobileContainer>
        </PatientAppShell>
      </ProtectedRoute>
    );
  }

  return (
    <ProtectedRoute allowedRoles={["PATIENT"]}>
      <SilentLogin />
      <PatientAppShell title="Medicine Reminders" subtitle="Never miss a dose. Set up your personalized reminders.">
        <MobileContainer>
          {error && (
            <div role="alert" className="mb-4 rounded-xl border border-red-300 bg-red-50 px-4 py-3 text-sm text-red-800">
              {error}
            </div>
          )}

          <div
            role="status"
            className="mb-6 rounded-xl border px-4 py-3 text-xs flex items-center gap-2"
            style={{
              background: "var(--surface)",
              borderColor: "var(--border)",
              color: "var(--text-secondary)",
            }}
          >
            <FaShieldAlt style={{ color: "var(--amber)", flexShrink: 0 }} aria-hidden="true" />
            <span>
              External SMS/Email Delivery: <strong className="font-mono">NOT_CONFIGURED</strong> — In-app reminders are active; external dispatch fails closed until provider credentials are configured.
            </span>
          </div>

          <PushOptInCard />

          <div className="grid grid-cols-1 xl:grid-cols-3 gap-6">
            {/* Form */}
            <div className="xl:col-span-1">
              <div className="bg-white dark:bg-slate-900 p-6 rounded-3xl border border-slate-200 dark:border-slate-800 shadow-sm">
                <h2 className="text-xl font-bold mb-6 flex items-center gap-2">
                  <FaPlus className="text-blue-500 text-sm" aria-hidden="true" />
                  New Reminder
                </h2>
                <form onSubmit={handleAddReminder} className="space-y-4">
                  <div>
                    <label htmlFor="rem-medicine" className="block text-sm font-bold text-slate-700 dark:text-slate-300 mb-2">Medicine Name</label>
                    <input
                      id="rem-medicine"
                      type="text"
                      value={newReminder.medicineName}
                      onChange={(e) => setNewReminder({ ...newReminder, medicineName: e.target.value })}
                      className="w-full p-3 bg-slate-50 dark:bg-slate-800 border-none rounded-xl text-slate-800 dark:text-slate-100 outline-none focus:ring-2 focus:ring-blue-500 mobile-touch-target"
                      required
                    />
                  </div>
                  <div>
                    <label htmlFor="rem-times" className="block text-sm font-bold text-slate-700 dark:text-slate-300 mb-2">Times (e.g. 08:00, 20:00)</label>
                    <input
                      id="rem-times"
                      type="text"
                      value={newReminder.times}
                      onChange={(e) => setNewReminder({ ...newReminder, times: e.target.value })}
                      className="w-full p-3 bg-slate-50 dark:bg-slate-800 border-none rounded-xl text-slate-800 dark:text-slate-100 outline-none focus:ring-2 focus:ring-blue-500 mobile-touch-target"
                      placeholder="08:00, 14:00"
                      required
                    />
                  </div>
                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                    <div>
                      <label htmlFor="rem-start" className="block text-sm font-bold text-slate-700 dark:text-slate-300 mb-2">Start Date</label>
                      <input
                        id="rem-start"
                        type="date"
                        value={newReminder.startDate}
                        onChange={(e) => setNewReminder({ ...newReminder, startDate: e.target.value })}
                        className="w-full p-3 bg-slate-50 dark:bg-slate-800 border-none rounded-xl text-slate-800 dark:text-slate-100 outline-none focus:ring-2 focus:ring-blue-500 mobile-touch-target"
                        required
                      />
                    </div>
                    <div>
                      <label htmlFor="rem-end" className="block text-sm font-bold text-slate-700 dark:text-slate-300 mb-2">End Date</label>
                      <input
                        id="rem-end"
                        type="date"
                        value={newReminder.endDate}
                        onChange={(e) => setNewReminder({ ...newReminder, endDate: e.target.value })}
                        className="w-full p-3 bg-slate-50 dark:bg-slate-800 border-none rounded-xl text-slate-800 dark:text-slate-100 outline-none focus:ring-2 focus:ring-blue-500 mobile-touch-target"
                      />
                    </div>
                  </div>
                  <div className="space-y-2 py-2">
                    <label className="flex items-center gap-2 cursor-pointer mobile-touch-target">
                      <input
                        type="checkbox"
                        checked={newReminder.notifyEmail}
                        onChange={(e) => setNewReminder({ ...newReminder, notifyEmail: e.target.checked })}
                        className="w-4 h-4 rounded border-none bg-slate-100 dark:bg-slate-800 text-blue-600 focus:ring-blue-500"
                      />
                      <span className="text-sm font-medium text-slate-700 dark:text-slate-300">Email Preference (Requires Provider)</span>
                    </label>
                    <label className="flex items-center gap-2 cursor-pointer mobile-touch-target">
                      <input
                        type="checkbox"
                        checked={newReminder.notifySMS}
                        onChange={(e) => setNewReminder({ ...newReminder, notifySMS: e.target.checked })}
                        className="w-4 h-4 rounded border-none bg-slate-100 dark:bg-slate-800 text-blue-600 focus:ring-blue-500"
                      />
                      <span className="text-sm font-medium text-slate-700 dark:text-slate-300">SMS Preference (Requires Provider)</span>
                    </label>
                  </div>
                  <button type="submit" className="w-full py-3.5 bg-blue-600 text-white font-bold rounded-2xl hover:bg-blue-700 transition-all shadow-lg shadow-blue-500/20 mobile-touch-target">
                    Set Reminder
                  </button>
                </form>
              </div>
            </div>

            {/* List */}
            <div className="xl:col-span-2 space-y-4">
              <h2 className="text-xl font-bold mb-4 text-slate-800 dark:text-slate-100">Active Reminders</h2>
              {reminders.length === 0 ? (
                <div className="bg-white dark:bg-slate-900 p-12 rounded-3xl text-center border border-slate-200 dark:border-slate-800 shadow-sm text-slate-500">
                  No medicine reminders set yet.
                </div>
              ) : (
                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  {reminders.map((rem) => (
                    <div key={rem.id} className={`bg-white dark:bg-slate-900 p-6 rounded-3xl border border-slate-200 dark:border-slate-800 shadow-sm transition-all ${!rem.isActive && "opacity-60 grayscale"}`}>
                      <div className="flex justify-between items-start mb-4">
                        <div className="flex items-center gap-4">
                          <div className="h-12 w-12 bg-rose-100 dark:bg-rose-900/30 text-rose-600 dark:text-rose-400 rounded-2xl flex items-center justify-center text-xl">
                            <FaCapsules aria-hidden="true" />
                          </div>
                          <div>
                            <h3 className="font-bold text-slate-800 dark:text-slate-100 text-lg">{rem.medicineName}</h3>
                            <p className="text-[10px] font-bold text-slate-400 uppercase tracking-widest">Ongoing</p>
                          </div>
                        </div>
                        <div className="flex gap-1">
                          <button
                            type="button"
                            onClick={() => handleToggle(rem.id)}
                            aria-label={`Toggle ${rem.medicineName} reminder`}
                            className="p-2 text-xl text-slate-400 hover:text-blue-500 transition-colors mobile-touch-target"
                          >
                            {rem.isActive ? <FaToggleOn className="text-blue-500" /> : <FaToggleOff />}
                          </button>
                          <button
                            type="button"
                            onClick={() => handleDelete(rem.id)}
                            aria-label={`Delete ${rem.medicineName} reminder`}
                            className="p-2 text-slate-400 hover:text-rose-500 transition-colors mobile-touch-target"
                          >
                            <FaTrash />
                          </button>
                        </div>
                      </div>

                      <div className="flex flex-wrap gap-2 mb-4">
                        {rem.times?.map((time) => (
                          <span key={time} className="px-3 py-1 bg-slate-50 dark:bg-slate-800 border border-slate-100 dark:border-slate-800 text-slate-600 dark:text-slate-400 text-xs font-bold rounded-xl flex items-center gap-2">
                            <FaBell className="text-[10px] text-blue-500" aria-hidden="true" /> {time}
                          </span>
                        ))}
                      </div>

                      <div className="flex items-center justify-between text-[10px] font-bold text-slate-400 uppercase pt-4 border-t border-slate-50 dark:border-slate-800">
                        <span>From: {rem.startDate}</span>
                        <span>{rem.notifyEmail ? "Email Pref On" : "Email Pref Off"}</span>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        </MobileContainer>
      </PatientAppShell>
    </ProtectedRoute>
  );
}

