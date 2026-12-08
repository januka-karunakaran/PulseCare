package com.hospital.backend.service.ehr;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EhrImportQuarantineServiceTest {
    private final EhrImportQuarantineService service = new EhrImportQuarantineService();

    @Test
    void failsClosedWhenDisabledAndRejectsXxe() {
        assertThrows(IllegalStateException.class, () -> service.stageExternalBundle(false, "{}"));
        assertThrows(SecurityException.class, () -> service.stageExternalBundle(true, "<!ENTITY xxe>"));
        assertEquals("QUARANTINED_PENDING_CLINICIAN_REVIEW", service.stageExternalBundle(true, "{}"));
    }
}
