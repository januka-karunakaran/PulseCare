# Radiology Safety Boundaries — Feature 07

1. **Human-Governed RIS**: No diagnostic AI, autonomous interpretation, or automated contrast dosing.
2. **Metadata-Only / No Live PACS**: Unless a verified PACS endpoint is configured, studies are explicitly metadata-only; no raw DICOM blobs in MongoDB.
3. **Immutable Signed Reports**: Finalized radiology reports cannot be edited; only append-only amendments/addenda by authorized radiologists.
4. **PHI & SSRF Protection**: `PhiRedactionUtil` applied to outbox notifications; allowlisted egress hosts for DICOMweb adapters.
