package com.hospital.backend.service.ehr;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationReconciliationViewServiceTest {
    private final MedicationReconciliationViewService service = new MedicationReconciliationViewService();

    @Test
    void surfacesDiscrepanciesWithoutAutoOrdering() {
        List<String> diffs = service.findDiscrepanciesForClinicianReview(
            List.of("Metformin"), List.of("Metformin", "Aspirin")
        );
        assertEquals(List.of("Aspirin"), diffs);
    }
}
