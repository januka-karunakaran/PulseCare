"use client";

import { useEffect, useState } from "react";
import ProtectedRoute from "@/app/components/ProtectedRoute";
import Sidebar from "@/app/components/Sidebar";
import Topbar from "@/app/components/Topbar";
import {
  configureInteropEndpoint,
  getInteropEndpoints,
  getInteropOrganizations,
  getInteropSystems,
  registerInteropOrganization,
  registerInteropSystem,
  updateInteropOrgStatus,
} from "@/services/interopService";
import { FaHospital, FaServer, FaLink } from "react-icons/fa";

const ORG_TYPES = ["HOSPITAL", "REFERENCE_LAB", "IMAGING_CENTER", "CLINIC", "PHARMACY", "HIE_HUB"];

export default function InteropOrganizationsPage() {
  const [orgs, setOrgs] = useState([]);
  const [systems, setSystems] = useState([]);
  const [endpoints, setEndpoints] = useState([]);
  const [error, setError] = useState("");
  const [orgForm, setOrgForm] = useState({ organizationCode: "", name: "", organizationType: "HOSPITAL", country: "LK" });
  const [sysForm, setSysForm] = useState({ systemCode: "", organizationId: "", systemName: "", authMode: "MTLS" });
  const [epForm, setEpForm] = useState({ systemId: "", endpointName: "", baseUrl: "", environment: "SANDBOX", protocol: "FHIR_R4_REST" });

  const loadAll = async () => {
    try {
      setError("");
      const [o, s, e] = await Promise.all([
        getInteropOrganizations(),
        getInteropSystems(),
        getInteropEndpoints(),
      ]);
      setOrgs(o || []);
      setSystems(s || []);
      setEndpoints(e || []);
    } catch (err) {
      setError(err.message || "Failed to load interoperability registry");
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
          <Topbar title="External Organizations, Systems & Endpoints" />
          <div className="content-area space-y-6">
            {error && <div className="p-3 rounded bg-red-50 text-red-700 border border-red-200 text-sm">{error}</div>}

            <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
              <form
                onSubmit={async (e) => {
                  e.preventDefault();
                  try {
                    await registerInteropOrganization(orgForm);
                    setOrgForm({ organizationCode: "", name: "", organizationType: "HOSPITAL", country: "LK" });
                    await loadAll();
                  } catch (err) {
                    setError(err.message);
                  }
                }}
                className="card p-5 space-y-2.5"
              >
                <h2 className="font-bold text-sm flex items-center gap-2"><FaHospital className="text-blue-600" /> Register Organization</h2>
                <input required placeholder="Org Code" value={orgForm.organizationCode} onChange={(e) => setOrgForm({ ...orgForm, organizationCode: e.target.value })} className="input-field w-full text-sm" />
                <input required placeholder="Organization Name" value={orgForm.name} onChange={(e) => setOrgForm({ ...orgForm, name: e.target.value })} className="input-field w-full text-sm" />
                <select value={orgForm.organizationType} onChange={(e) => setOrgForm({ ...orgForm, organizationType: e.target.value })} className="input-field w-full text-sm">
                  {ORG_TYPES.map((t) => <option key={t} value={t}>{t}</option>)}
                </select>
                <button type="submit" className="btn btn-primary w-full text-sm">Register Organization</button>
              </form>

              <form
                onSubmit={async (e) => {
                  e.preventDefault();
                  try {
                    await registerInteropSystem(sysForm);
                    setSysForm({ systemCode: "", organizationId: "", systemName: "", authMode: "MTLS" });
                    await loadAll();
                  } catch (err) {
                    setError(err.message);
                  }
                }}
                className="card p-5 space-y-2.5"
              >
                <h2 className="font-bold text-sm flex items-center gap-2"><FaServer className="text-indigo-600" /> Register System</h2>
                <select required value={sysForm.organizationId} onChange={(e) => setSysForm({ ...sysForm, organizationId: e.target.value })} className="input-field w-full text-sm">
                  <option value="">Select Organization...</option>
                  {orgs.map((o) => <option key={o.id} value={o.id}>{o.organizationCode} — {o.name}</option>)}
                </select>
                <input required placeholder="System Code" value={sysForm.systemCode} onChange={(e) => setSysForm({ ...sysForm, systemCode: e.target.value })} className="input-field w-full text-sm" />
                <input required placeholder="System Name" value={sysForm.systemName} onChange={(e) => setSysForm({ ...sysForm, systemName: e.target.value })} className="input-field w-full text-sm" />
                <button type="submit" className="btn btn-primary w-full text-sm">Register System</button>
              </form>

              <form
                onSubmit={async (e) => {
                  e.preventDefault();
                  try {
                    await configureInteropEndpoint(epForm);
                    setEpForm({ systemId: "", endpointName: "", baseUrl: "", environment: "SANDBOX", protocol: "FHIR_R4_REST" });
                    await loadAll();
                  } catch (err) {
                    setError(err.message);
                  }
                }}
                className="card p-5 space-y-2.5"
              >
                <h2 className="font-bold text-sm flex items-center gap-2"><FaLink className="text-emerald-600" /> Configure Endpoint</h2>
                <select required value={epForm.systemId} onChange={(e) => setEpForm({ ...epForm, systemId: e.target.value })} className="input-field w-full text-sm">
                  <option value="">Select System...</option>
                  {systems.map((s) => <option key={s.id} value={s.id}>{s.systemCode} — {s.systemName}</option>)}
                </select>
                <input required placeholder="Endpoint Name" value={epForm.endpointName} onChange={(e) => setEpForm({ ...epForm, endpointName: e.target.value })} className="input-field w-full text-sm" />
                <input required placeholder="https://partner.hospital.org/fhir" value={epForm.baseUrl} onChange={(e) => setEpForm({ ...epForm, baseUrl: e.target.value })} className="input-field w-full text-sm" />
                <select value={epForm.environment} onChange={(e) => setEpForm({ ...epForm, environment: e.target.value })} className="input-field w-full text-sm">
                  <option value="SANDBOX">SANDBOX</option>
                  <option value="STAGING">STAGING</option>
                  <option value="PRODUCTION">PRODUCTION (HTTPS required)</option>
                </select>
                <button type="submit" className="btn btn-primary w-full text-sm">Save Endpoint</button>
              </form>
            </div>

            <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
              <div className="card p-5 space-y-2">
                <h3 className="font-bold text-sm">Registered Organizations ({orgs.length})</h3>
                {orgs.map((o) => (
                  <div key={o.id} className="p-2.5 rounded border text-xs flex justify-between items-center">
                    <div>
                      <strong>{o.organizationCode}</strong> — {o.name} ({o.organizationType})
                      <span className="ml-2 badge badge-info">{o.status}</span>
                    </div>
                    {o.status !== "ACTIVE" && (
                      <button
                        onClick={async () => {
                          await updateInteropOrgStatus(o.id, "ACTIVE");
                          await loadAll();
                        }}
                        className="text-emerald-600 font-semibold hover:underline"
                      >
                        Activate
                      </button>
                    )}
                  </div>
                ))}
              </div>

              <div className="card p-5 space-y-2">
                <h3 className="font-bold text-sm">Configured Endpoints ({endpoints.length})</h3>
                {endpoints.map((ep) => (
                  <div key={ep.id} className="p-2.5 rounded border text-xs flex justify-between items-center">
                    <div>
                      <strong>{ep.endpointName}</strong> ({ep.environment}) — <span className="font-mono">{ep.baseUrl}</span>
                    </div>
                    <span className="badge badge-warning">{ep.lastHealthStatus || ep.status}</span>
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
