package com.hospital.backend.service.interop;

import com.hospital.backend.controller.ehr.FhirR4CapabilityController;
import com.hospital.backend.service.ehr.FhirClinicalResourceProjectionService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FhirR4CapabilityExtensionTest {

    @Test
    @SuppressWarnings("unchecked")
    void capabilityStatement_listsExtendedFhirR4Resources() {
        FhirR4CapabilityController controller = new FhirR4CapabilityController();
        Map<String, Object> body = controller.capabilityStatement().getBody();
        assertNotNull(body);
        assertEquals("4.0.1", body.get("fhirVersion"));
        List<String> resources = (List<String>) body.get("supportedResources");
        assertTrue(resources.containsAll(List.of("Patient", "Practitioner", "ServiceRequest", "Specimen", "DiagnosticReport", "Bundle")));
    }

    @Test
    void clinicalProjection_returnsOperationOutcomeForUnsupportedResource() {
        FhirClinicalResourceProjectionService service = new FhirClinicalResourceProjectionService();
        Map<String, Object> outcome = service.projectResource("UnsupportedCustomType", "1", "pat-1");
        assertEquals("OperationOutcome", outcome.get("resourceType"));
    }
}
