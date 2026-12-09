package com.hospital.backend.biomedical;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.hospital.backend.service.biomedical.BiomedicalCalibrationService;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class BiomedicalCalibrationServiceTest {

    @Test
    void blocksExpiredOrFailedCalibration() {
        BiomedicalCalibrationService service = new BiomedicalCalibrationService();
        assertEquals("NOT_CONFIGURED", service.getExternalCertificateVerifierStatus());
        assertThrows(IllegalStateException.class, () -> service.assertClearedForClinicalUse(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 9), true));
        assertThrows(IllegalStateException.class, () -> service.assertClearedForClinicalUse(
                LocalDate.of(2026, 12, 31), LocalDate.of(2026, 12, 9), false));
    }
}
