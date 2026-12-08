package com.hospital.backend.service.transport;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DisabledRouteEtaAdvisoryAdapterTest {
    private final DisabledRouteEtaAdvisoryAdapter adapter = new DisabledRouteEtaAdvisoryAdapter();

    @Test
    void returnsUnavailableNotConfigured() {
        assertEquals("UNAVAILABLE_NOT_CONFIGURED", adapter.getStatus());
        assertNull(adapter.getEstimatedMinutes("A", "B"));
    }
}
