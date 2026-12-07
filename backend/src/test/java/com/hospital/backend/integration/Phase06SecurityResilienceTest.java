package com.hospital.backend.integration;

import com.hospital.backend.util.PhiRedactionUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Phase06SecurityResilienceTest {

    @Test
    void phiRedaction_masksSensitiveIdentifiers() {
        String redacted = PhiRedactionUtil.redact("ICU update for patient@example.com");
        assertFalse(redacted.contains("patient@example.com"));
    }
}
