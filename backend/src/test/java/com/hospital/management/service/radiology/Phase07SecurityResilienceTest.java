package com.hospital.management.service.radiology;

import com.hospital.backend.service.impl.MetadataOnlyDicomWebAdapter;
import com.hospital.backend.util.PhiRedactionUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class Phase07SecurityResilienceTest {

    @Test
    void metadataOnlyAdapterReportsNotConfigured() {
        MetadataOnlyDicomWebAdapter adapter = new MetadataOnlyDicomWebAdapter();
        assertEquals("NOT_CONFIGURED_METADATA_ONLY", adapter.getAdapterStatus());
    }

    @Test
    void phiRedactionUtilRedactsSensitiveTokens() {
        String redacted = PhiRedactionUtil.redact("Patient John Doe SSN 123-45-6789");
        assertFalse(redacted.contains("123-45-6789"));
    }
}
