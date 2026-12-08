package com.hospital.backend.service.transport;

import com.hospital.backend.util.PhiRedactionUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class Phase09SecurityResilienceTest {

    @Test
    void routeEtaAdapterDefaultsToUnavailableNotConfigured() {
        DisabledRouteEtaAdvisoryAdapter adapter = new DisabledRouteEtaAdvisoryAdapter();
        assertEquals("UNAVAILABLE_NOT_CONFIGURED", adapter.getStatus());
    }

    @Test
    void phiRedactionUtilRedactsDispatchTokens() {
        String redacted = PhiRedactionUtil.redact("Dispatch to patient@example.com 555-123-4567");
        assertFalse(redacted.contains("patient@example.com"));
        assertFalse(redacted.contains("555-123-4567"));
    }
}
