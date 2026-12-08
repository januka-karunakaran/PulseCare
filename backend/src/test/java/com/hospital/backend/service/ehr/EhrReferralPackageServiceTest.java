package com.hospital.backend.service.ehr;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EhrReferralPackageServiceTest {
    private final EhrReferralPackageService service = new EhrReferralPackageService();

    @Test
    void requiresHumanApprovalAndManualExportMode() {
        assertThrows(IllegalArgumentException.class, () -> service.buildPackage("PAT-1", "HOSP-B", ""));
        assertEquals("MANUAL_EXPORT_NO_AUTO_TRANSMIT",
            service.buildPackage("PAT-1", "HOSP-B", "DOC-1").transmissionMode());
    }
}
