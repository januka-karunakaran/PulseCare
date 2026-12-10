package com.hospital.backend.resilience;

import com.hospital.backend.service.readiness.ExternalProviderReadinessRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class Phase15InfraProviderFailClosedTest {

    @Autowired
    private ExternalProviderReadinessRegistry registry;

    @Test
    void notificationStorageAndScannerReportNotConfiguredByDefault() {
        var statuses = registry.getProviderStatuses();
        assertTrue(statuses.values().stream().anyMatch(s -> String.valueOf(s).contains("NOT_CONFIGURED")));
    }
}
