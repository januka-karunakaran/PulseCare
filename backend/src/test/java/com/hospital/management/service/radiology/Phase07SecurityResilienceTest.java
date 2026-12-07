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
        assertEquals("NOT_CONFIGURED_METADATA_ONLY", adapter.getMode());
    }

    @Test
    void phiRedactionUtilRedactsSensitiveTokens() {
        String redacted = PhiRedactionUtil.redact("Contact patient@example.com or 555-123-4567");
        assertFalse(redacted.contains("patient@example.com"));
        assertFalse(redacted.contains("555-123-4567"));
    }
}
