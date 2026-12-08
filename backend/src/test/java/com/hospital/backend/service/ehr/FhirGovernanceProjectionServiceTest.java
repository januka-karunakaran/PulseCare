package com.hospital.backend.service.ehr;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FhirGovernanceProjectionServiceTest {
    private final FhirGovernanceProjectionService service = new FhirGovernanceProjectionService();

    @Test
    void projectsConsentAndAuditEvent() {
        assertEquals("Consent", service.projectConsent("DIR-1", "active").get("resourceType"));
        assertEquals("AuditEvent", service.projectAuditEvent("AUD-1", "R").get("resourceType"));
    }
}
