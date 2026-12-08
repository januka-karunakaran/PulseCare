package com.hospital.backend.service.ehr;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class FhirGovernanceProjectionService {

    public Map<String, Object> projectConsent(String directiveId, String status) {
        return Map.of("resourceType", "Consent", "id", directiveId, "status", status);
    }

    public Map<String, Object> projectAuditEvent(String eventId, String action) {
        return Map.of("resourceType", "AuditEvent", "id", eventId, "action", action);
    }
}
