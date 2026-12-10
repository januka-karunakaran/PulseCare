package com.hospital.backend.readiness;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.hospital.backend.service.readiness.SystemReadinessAuditService;
import org.junit.jupiter.api.Test;

class SystemReadinessAuditServiceTest {

    @Test
    void reportsExternalProvidersAsNotConfigured() {
        SystemReadinessAuditService service = new SystemReadinessAuditService();
        assertEquals("NOT_CONFIGURED", service.getModuleReadinessSnapshot().get("external_providers"));
    }
}
