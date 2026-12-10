package com.hospital.backend.readiness;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.hospital.backend.service.readiness.SystemHealthReadinessService;
import org.junit.jupiter.api.Test;

class SystemHealthReadinessServiceTest {

    @Test
    void distinguishesDatabaseReadinessFromOptionalProviders() {
        SystemHealthReadinessService service = new SystemHealthReadinessService();
        assertEquals("DOWN", service.evaluateReadiness(false).get("readiness"));
        assertEquals("UP", service.evaluateReadiness(true).get("readiness"));
        assertEquals("NOT_CONFIGURED", service.evaluateReadiness(true).get("optionalExternalProviders"));
    }
}
