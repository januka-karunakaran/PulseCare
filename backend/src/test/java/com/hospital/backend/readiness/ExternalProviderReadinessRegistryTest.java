package com.hospital.backend.readiness;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.hospital.backend.service.readiness.ExternalProviderReadinessRegistry;
import org.junit.jupiter.api.Test;

class ExternalProviderReadinessRegistryTest {

    @Test
    void allUnconfiguredExternalProvidersReportExplicitStatus() {
        ExternalProviderReadinessRegistry registry = new ExternalProviderReadinessRegistry();
        var statuses = registry.getProviderStatuses();
        assertEquals("NOT_CONFIGURED", statuses.get("telemedicine_media"));
        assertEquals("NOT_CONFIGURED", statuses.get("payroll_banking"));
        assertEquals("METADATA_ONLY_NO_PACS", statuses.get("radiology_pacs"));
    }
}
