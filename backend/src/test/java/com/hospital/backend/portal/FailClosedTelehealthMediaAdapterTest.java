package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hospital.backend.service.portal.FailClosedTelehealthMediaAdapter;
import org.junit.jupiter.api.Test;

class FailClosedTelehealthMediaAdapterTest {

    @Test
    void returnsNotConfiguredAndFailsClosedOnJoinGrant() {
        FailClosedTelehealthMediaAdapter adapter = new FailClosedTelehealthMediaAdapter();
        assertEquals("NOT_CONFIGURED", adapter.getProviderStatus());
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> adapter.createJoinGrant("apt-1", "user-1", "PATIENT"));
        assertTrue(ex.getMessage().contains("NOT_CONFIGURED"));
    }
}
