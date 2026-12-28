package com.hospital.backend.service.interop.fhir;

import com.hospital.backend.dto.interop.BundleProcessingReport;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FhirBundleProcessingServiceTest {

    private final FhirBundleProcessingService service = new FhirBundleProcessingService();

    @Test
    void validateAndPlan_ordersDependenciesAndRejectsBrokenDocumentBundle() {
        BundleProcessingReport ok = service.validateAndPlan(Map.of(
                "resourceType", "Bundle",
                "type", "collection",
                "entry", List.of(
                        Map.of("resource", Map.of("resourceType", "Observation", "id", "obs-1")),
                        Map.of("resource", Map.of("resourceType", "Patient", "id", "pat-1"))
                )
        ));
        assertTrue(ok.isValid());
        assertEquals(List.of("Patient", "Observation"), ok.getProcessingOrder());

        BundleProcessingReport badDoc = service.validateAndPlan(Map.of(
                "resourceType", "Bundle",
                "type", "document",
                "entry", List.of(Map.of("resource", Map.of("resourceType", "Patient", "id", "pat-1")))
        ));
        assertFalse(badDoc.isValid());
        assertTrue(badDoc.getProcessingOrder().isEmpty());
    }
}
