package com.hospital.backend.service.insurance;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DisabledPayerInteroperabilityAdapterTest {
    @Test
    void defaultsToNotConfigured() {
        assertEquals("NOT_CONFIGURED", new DisabledPayerInteroperabilityAdapter().getAdapterStatus());
    }
}
