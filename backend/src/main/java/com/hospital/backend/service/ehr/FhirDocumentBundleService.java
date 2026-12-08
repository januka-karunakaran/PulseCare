package com.hospital.backend.service.ehr;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class FhirDocumentBundleService {

    public Map<String, Object> buildDocumentBundle(String compositionId, String patientId) {
        Map<String, Object> composition = Map.of(
            "resource", Map.of(
                "resourceType", "Composition",
                "id", compositionId,
                "status", "final",
                "subject", Map.of("reference", "Patient/" + patientId)
            )
        );
        Map<String, Object> patient = Map.of(
            "resource", Map.of("resourceType", "Patient", "id", patientId)
        );
        return Map.of(
            "resourceType", "Bundle",
            "type", "document",
            "entry", List.of(composition, patient)
        );
    }
}
