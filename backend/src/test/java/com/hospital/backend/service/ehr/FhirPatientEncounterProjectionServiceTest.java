package com.hospital.backend.service.ehr;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FhirPatientEncounterProjectionServiceTest {
    private final FhirPatientEncounterProjectionService service = new FhirPatientEncounterProjectionService();

    @Test
    void enforcesIdorAndProjectsR4Patient() {
        assertThrows(SecurityException.class, () -> service.projectPatient("PAT-1", "PAT-2", false));
        assertEquals("Patient", service.projectPatient("PAT-1", "PAT-1", false).get("resourceType"));
    }
}
