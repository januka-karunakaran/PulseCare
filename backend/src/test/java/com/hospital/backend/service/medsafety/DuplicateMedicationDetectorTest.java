package com.hospital.backend.service.medsafety;

import com.hospital.backend.enums.medsafety.MedicationDiscrepancyType;
import com.hospital.backend.model.medsafety.MedicationIdentity;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DuplicateMedicationDetectorTest {

    private final DuplicateMedicationDetector detector =
            new DuplicateMedicationDetector(new MedicationIdentityNormalizer());

    @Test
    void distinguishesExactAndPossibleDuplicatesWithoutMutatingInput() {
        var m1 = MedicationIdentity.builder().genericName("Paracetamol").strength("500mg").form("Tablet").build();
        var m2 = MedicationIdentity.builder().genericName("paracetamol").strength("500mg").form("tablet").build();
        var m3 = MedicationIdentity.builder().genericName("Paracetamol").strength("1000mg").form("Tablet").build();

        var results = detector.detect(List.of(m1, m2, m3));
        assertEquals(2, results.size());
        assertEquals(MedicationDiscrepancyType.EXACT_DUPLICATE, results.get(0).type());
        assertEquals(MedicationDiscrepancyType.POSSIBLE_DUPLICATE, results.get(1).type());
    }
}
