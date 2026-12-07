package com.hospital.backend.service;

import com.hospital.backend.service.impl.MetadataOnlyDicomWebAdapter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DicomWebAdapterTest {

    @Test
    void defaultAdapter_reportsNotConfiguredMetadataOnly() {
        DicomWebAdapter adapter = new MetadataOnlyDicomWebAdapter();
        assertFalse(adapter.isConfigured());
        assertEquals("NOT_CONFIGURED_METADATA_ONLY", adapter.getMode());
    }
}
