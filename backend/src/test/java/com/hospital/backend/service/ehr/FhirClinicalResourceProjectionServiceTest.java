package com.hospital.backend.service.ehr;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FhirClinicalResourceProjectionServiceTest {
    private final FhirClinicalResourceProjectionService service = new FhirClinicalResourceProjectionService();

    @Test
    void returnsOperationOutcomeForUnsupportedResource() {
        assertEquals("OperationOutcome", service.projectResource("UnknownResource", "1", "PAT-1").get("resourceType"));
        assertEquals("Condition", service.projectResource("Condition", "1", "PAT-1").get("resourceType"));
    }
}
