package com.hospital.backend.service.cdss;

import com.hospital.backend.enums.cdss.ConsciousnessLevel;
import com.hospital.backend.enums.cdss.OxygenSaturationScale;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.ClinicalObservation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CdssObservationValidatorTest {

    private final CdssObservationValidator validator = new CdssObservationValidator();

    @Test
    void acceptsValidPhysiologicalObservation() {
        ClinicalObservation obs = ClinicalObservation.builder()
                .patientId("pat-1")
                .respiratoryRate(18)
                .oxygenSaturation(97)
                .oxygenSaturationScale(OxygenSaturationScale.SCALE_1)
                .supplementalOxygen(false)
                .systolicBp(120)
                .heartRate(75)
                .temperature(36.8)
                .consciousnessLevel(ConsciousnessLevel.ALERT)
                .build();
        assertDoesNotThrow(() -> validator.validateForCdss(obs));
    }

    @Test
    void rejectsOutOfRangeAndMissingScale() {
        ClinicalObservation badRr = ClinicalObservation.builder()
                .patientId("pat-1")
                .respiratoryRate(180)
                .build();
        assertThrows(BadRequestException.class, () -> validator.validateForCdss(badRr));

        ClinicalObservation missingScale = ClinicalObservation.builder()
                .patientId("pat-1")
                .oxygenSaturation(95)
                .build();
        assertThrows(BadRequestException.class, () -> validator.validateForCdss(missingScale));
    }
}
