# PulseCare 2.0 — Observability, Health Probes & MongoDB Index Audit

## 1. Health & Readiness Probes
- **Application Health:** `GET /api/health` (verified by `HealthControllerTest`)
- **Actuator Liveness/Readiness:** `/actuator/health`

## 2. Phase 03 Compound MongoDB Indexes
All Phase 03 collections use `@CompoundIndexes` to prevent collection scans on hot paths:
- `pharmacy_purchase_orders`: `po_number_uidx`, `po_supplier_status_idx`, `po_status_created_idx`
- `pharmacy_stock_batches`: `pharm_batch_fefo_idx`, `pharm_batch_med_num_idx`, `pharm_batch_status_exp_idx`
- `staff_profiles`: `staff_user_uidx`, `staff_dept_role_idx`
- `shift_assignments`: `shift_assign_user_time_idx`, `shift_assign_period_dept_idx`
- `clinical_tasks`: `ctask_patient_status_idx`, `ctask_role_status_due_idx`, `ctask_assignee_status_idx`
- `clinical_handoffs`: `handoff_patient_idx`, `handoff_recipient_status_idx`
- `clinical_checklists`: `checklist_patient_type_idx`
