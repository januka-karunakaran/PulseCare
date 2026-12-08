package com.hospital.backend.service.ehr;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FailClosedBinaryStorageAdapterTest {
    private final FailClosedBinaryStorageAdapter adapter = new FailClosedBinaryStorageAdapter();

    @Test
    void failsClosedWhenNotConfigured() {
        assertEquals("NOT_CONFIGURED", adapter.getStorageStatus());
        assertThrows(IllegalStateException.class, () -> adapter.storePrivate("key", new byte[]{1}));
    }
}
