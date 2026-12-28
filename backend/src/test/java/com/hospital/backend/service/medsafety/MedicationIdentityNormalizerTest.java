package com.hospital.backend.service.medsafety;

import com.hospital.backend.model.medsafety.MedicationIdentity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationIdentityNormalizerTest {

    private final MedicationIdentityNormalizer normalizer = new MedicationIdentityNormalizer();

    @Test
    void normalizesGenericStrengthAndFormIntoCanonicalKey() {
        MedicationIdentity id = MedicationIdentity.builder()
                .genericName("  Amoxicillin ")
                .brandName("Amoxil")
                .strength("500 mg")
                .form("Capsule")
                .route("ORAL")
                .build();
        MedicationIdentity normalized = normalizer.normalize(id);
        assertEquals("AMOXICILLIN|500_MG|CAPSULE", normalized.getNormalizedKey());
    }
}
