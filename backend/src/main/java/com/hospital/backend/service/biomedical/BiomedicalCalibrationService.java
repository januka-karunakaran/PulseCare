package com.hospital.backend.service.biomedical;

import java.time.LocalDate;
import org.springframework.stereotype.Service;

@Service
public class BiomedicalCalibrationService {

    public String getExternalCertificateVerifierStatus() {
        return "NOT_CONFIGURED";
    }

    public void assertClearedForClinicalUse(LocalDate calibrationDueDate, LocalDate today, boolean inspectionPassed) {
        if (!inspectionPassed || calibrationDueDate.isBefore(today)) {
            throw new IllegalStateException("Equipment failed safety inspection or calibration expired");
        }
    }
}
