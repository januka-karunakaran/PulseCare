"use client";

import { useState, useEffect } from "react";
import { getSuppliers, createSupplier, approveSupplier, suspendSupplier } from "@/services/procurementService";

export default function SuppliersPage() {
  const [suppliers, setSuppliers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [showModal, setShowModal] = useState(false);
  const [formData, setFormData] = useState({
    name: "",
    supplierCode: "",
    contactPerson: "",
    email: "",
    phone: "",
    address: "",
    paymentTerms: "NET_30",
  });

  const loadSuppliers = async () => {
    try {
      setLoading(true);
      const res = await getSuppliers(0, 50);
      if (res.success && res.data) {
        setSuppliers(res.data.content || []);
      }
    } catch (err) {
      setError(err.message || "Failed to load suppliers");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadSuppliers();
  }, []);

  const handleCreate = async (e) => {
    e.preventDefault();
    try {
      const res = await createSupplier(formData);
      if (res.success) {
        setShowModal(false);
        setFormData({
          name: "",
          supplierCode: "",
          contactPerson: "",
          email: "",
          phone: "",
          address: "",
          paymentTerms: "NET_30",
        });
        loadSuppliers();
      }
    } catch (err) {
      alert("Error: " + (err.message || "Failed to create supplier"));
    }
  };

  const handleApprove = async (id) => {
    try {
      await approveSupplier(id);
      loadSuppliers();
    } catch (err) {
      alert("Error: " + (err.message || "Failed to approve supplier"));
    }
  };

  const handleSuspend = async (id) => {
    const reason = prompt("Enter reason for suspension:");
    if (!reason) return;
    try {
      await suspendSupplier(id, reason);
      loadSuppliers();
    } catch (err) {
      alert("Error: " + (err.message || "Failed to suspend supplier"));
    }
  };

  return (
    <div className="p-6 space-y-6">
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Supplier Directory</h1>
          <p className="text-sm text-gray-500">Manage qualified pharmaceutical and hospital equipment vendors</p>
        </div>
        <button
          onClick={() => setShowModal(true)}
          className="px-4 py-2 bg-indigo-600 text-white rounded-md hover:bg-indigo-700 transition"
        >
          Add Supplier
        </button>
      </div>

      {error && <div className="p-4 bg-red-50 text-red-700 rounded-md">{error}</div>}

      <div className="bg-white shadow rounded-lg overflow-hidden border border-gray-200">
        <table className="min-w-full divide-y divide-gray-200">
          <thead className="bg-gray-50">
            <tr>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Code</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Name</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Contact</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Status</th>
              <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
            </tr>
          </thead>
          <tbody className="bg-white divide-y divide-gray-200">
            {loading ? (
              <tr>
                <td colSpan={5} className="text-center py-8 text-gray-400">Loading suppliers...</td>
              </tr>
            ) : suppliers.length === 0 ? (
              <tr>
                <td colSpan={5} className="text-center py-8 text-gray-400">No suppliers found.</td>
              </tr>
            ) : (
              suppliers.map((s) => (
                <tr key={s.id}>
                  <td className="px-6 py-4 whitespace-nowrap text-sm font-semibold text-gray-900">{s.supplierCode}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{s.name}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                    <div>{s.contactPerson}</div>
                    <div className="text-xs text-gray-400">{s.email} | {s.phone}</div>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap">
                    <span className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${
                      s.status === "APPROVED"
                        ? "bg-green-100 text-green-800"
                        : s.status === "SUSPENDED"
                        ? "bg-red-100 text-red-800"
                        : "bg-yellow-100 text-yellow-800"
                    }`}>
                      {s.status}
                    </span>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium space-x-2">
                    {s.status === "PENDING_APPROVAL" || s.status === "DRAFT" ? (
                      <button
                        onClick={() => handleApprove(s.id)}
                        className="text-green-600 hover:text-green-900"
                      >
                        Approve
                      </button>
                    ) : null}
                    {s.status === "APPROVED" ? (
                      <button
                        onClick={() => handleSuspend(s.id)}
                        className="text-red-600 hover:text-red-900"
                      >
                        Suspend
                      </button>
                    ) : null}
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      {showModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-50">
          <div className="bg-white rounded-lg p-6 max-w-md w-full space-y-4">
            <h3 className="text-lg font-bold text-gray-900">Add New Supplier</h3>
            <form onSubmit={handleCreate} className="space-y-3">
              <div>
                <label className="block text-xs font-medium text-gray-700">Code</label>
                <input
                  required
                  type="text"
                  value={formData.supplierCode}
                  onChange={(e) => setFormData({ ...formData, supplierCode: e.target.value })}
                  className="mt-1 block w-full border border-gray-300 rounded-md p-2 text-sm"
                  placeholder="e.g. SUP-APEX"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-gray-700">Company Name</label>
                <input
                  required
                  type="text"
                  value={formData.name}
                  onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                  className="mt-1 block w-full border border-gray-300 rounded-md p-2 text-sm"
                  placeholder="e.g. Apex Pharmaceuticals Ltd"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-gray-700">Contact Person</label>
                <input
                  required
                  type="text"
                  value={formData.contactPerson}
                  onChange={(e) => setFormData({ ...formData, contactPerson: e.target.value })}
                  className="mt-1 block w-full border border-gray-300 rounded-md p-2 text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-gray-700">Email</label>
                <input
                  required
                  type="email"
                  value={formData.email}
                  onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                  className="mt-1 block w-full border border-gray-300 rounded-md p-2 text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-gray-700">Phone</label>
                <input
                  required
                  type="text"
                  value={formData.phone}
                  onChange={(e) => setFormData({ ...formData, phone: e.target.value })}
                  className="mt-1 block w-full border border-gray-300 rounded-md p-2 text-sm"
                />
              </div>
              <div className="flex justify-end space-x-2 pt-2">
                <button
                  type="button"
                  onClick={() => setShowModal(false)}
                  className="px-4 py-2 border rounded-md text-gray-600 hover:bg-gray-50"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-indigo-600 text-white rounded-md hover:bg-indigo-700"
                >
                  Save Supplier
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
