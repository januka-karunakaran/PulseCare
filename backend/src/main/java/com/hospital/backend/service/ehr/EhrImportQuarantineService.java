package com.hospital.backend.service.ehr;

import org.springframework.stereotype.Service;

@Service
public class EhrImportQuarantineService {

    public String stageExternalBundle(boolean importEnabled, String payload) {
        if (!importEnabled) {
            throw new IllegalStateException("External FHIR import is OFF_BY_DEFAULT");
        }
        if (payload == null || payload.contains("<!ENTITY") || payload.length() > 1_000_000) {
            throw new SecurityException("Rejected unsafe or oversized external payload");
        }
        return "QUARANTINED_PENDING_CLINICIAN_REVIEW";
    }
}
