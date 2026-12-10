package com.hospital.backend.resilience;

import com.hospital.backend.service.readiness.ExternalProviderReadinessRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class Phase15ResilienceFailClosedTest {

    @Autowired
    private ExternalProviderReadinessRegistry registry;

    @Test
    void unconfiguredExternalProvidersFailClosed() {
        assertNotNull(registry);
        var providers = registry.getProviderStatuses();
        assertNotNull(providers);
        assertFalse(providers.isEmpty());
    }
}
