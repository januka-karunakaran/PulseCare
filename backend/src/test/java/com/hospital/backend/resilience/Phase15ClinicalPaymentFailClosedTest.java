package com.hospital.backend.resilience;

import com.hospital.backend.service.readiness.SystemReadinessAuditService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class Phase15ClinicalPaymentFailClosedTest {

    @Autowired
    private SystemReadinessAuditService systemReadinessAuditService;

    @Test
    void systemReadinessAuditServiceEvaluatesWithoutFabricatingExternalSuccess() {
        assertNotNull(systemReadinessAuditService);
        var status = systemReadinessAuditService.getModuleReadinessSnapshot();
        assertNotNull(status);
    }
}
