# Feature 07 API Contracts

- `/api/radiology/modalities` — Modality & room catalog (`ADMIN`)
- `/api/radiology/procedures` — Imaging procedure catalog (`ADMIN`, `DOCTOR`)
- `/api/radiology/orders` — Radiology orders (`DOCTOR`, `ADMIN`, `PATIENT` own-case read)
- `/api/radiology/schedule` — Conflict-safe imaging scheduling
- `/api/radiology/studies` — Accession & ImagingStudy metadata
- `/api/radiology/reports` — Draft, signoff, amendment (`DOCTOR` / `RADIOLOGIST`)
- `/api/radiology/billing` — Idempotent charge capture (`ADMIN`, `FINANCE`)
- `/api/radiology/analytics` — Utilization & turnaround (`ADMIN`, `DOCTOR`, `FINANCE`)
