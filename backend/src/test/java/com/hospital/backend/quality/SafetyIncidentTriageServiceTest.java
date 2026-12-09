package com.hospital.backend.quality;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.hospital.backend.service.quality.SafetyIncidentTriageService;
import org.junit.jupiter.api.Test;

class SafetyIncidentTriageServiceTest {

    @Test
    void requiresHumanReviewerForSeverityConfirmation() {
        SafetyIncidentTriageService service = new SafetyIncidentTriageService();
        assertThrows(SecurityException.class, () -> service.confirmSeverity("inc-1", "LOW", "HIGH", ""));
        assertEquals("HIGH", service.confirmSeverity("inc-1", "LOW", "HIGH", "rev-1").get("confirmedSeverity"));
    }
}
