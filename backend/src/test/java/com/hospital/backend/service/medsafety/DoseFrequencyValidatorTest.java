package com.hospital.backend.service.medsafety;

import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.medsafety.MedicationIdentity;
import com.hospital.backend.model.medsafety.StructuredDoseOrder;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DoseFrequencyValidatorTest {

    private final DoseFrequencyValidator validator = new DoseFrequencyValidator();

    @Test
    void acceptsValidStructuredDoseOrderAndRejectsContradictoryOrNegativeInputs() {
        var valid = StructuredDoseOrder.builder()
                .medication(MedicationIdentity.builder().genericName("Amoxicillin").build())
                .doseAmount(new BigDecimal("500"))
                .doseUnit("mg")
                .route("ORAL")
                .frequency("TDS")
                .durationDays(5)
                .build();
        assertDoesNotThrow(() -> validator.validate(valid));

        var zeroDose = StructuredDoseOrder.builder()
                .medication(MedicationIdentity.builder().genericName("Amoxicillin").build())
                .doseAmount(BigDecimal.ZERO).doseUnit("mg").route("ORAL").frequency("TDS").build();
        assertThrows(BadRequestException.class, () -> validator.validate(zeroDose));

        var contradictoryStat = StructuredDoseOrder.builder()
                .medication(MedicationIdentity.builder().genericName("Adrenaline").build())
                .doseAmount(new BigDecimal("1")).doseUnit("mg").route("IV").frequency("STAT").durationDays(7).build();
        assertThrows(BadRequestException.class, () -> validator.validate(contradictoryStat));
    }
}
