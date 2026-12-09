package com.hospital.backend.quality;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.hospital.backend.model.quality.SafetyIncidentReport;
import com.hospital.backend.service.quality.SafetyNearMissService;
import org.junit.jupiter.api.Test;

class SafetyNearMissServiceTest {

    @Test
    void protectsReporterIdentityFromUnauthorizedRoles() {
        SafetyNearMissService service = new SafetyNearMissService();
        SafetyIncidentReport report = SafetyIncidentReport.builder()
                .id("inc-1")
                .category("NEAR_MISS")
                .reporterStaffId("nurse-99")
                .build();

        assertEquals("[REDACTED_REPORTER]", service.projectForViewer(report, "DOCTOR").get("reporterStaffId"));
        assertEquals("nurse-99", service.projectForViewer(report, "SAFETY_OFFICER").get("reporterStaffId"));
    }
}
