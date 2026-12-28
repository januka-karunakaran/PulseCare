package com.hospital.backend.service.ehr;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class FhirClinicalResourceProjectionService {

    private static final List<String> SUPPORTED_TYPES = List.of(
            "Condition", "AllergyIntolerance", "Observation", "DiagnosticReport",
            "Procedure", "CarePlan", "Medication", "MedicationRequest",
            "ServiceRequest", "Specimen", "Practitioner", "Organization", "Bundle"
    );

    public Map<String, Object> projectResource(String resourceType, String id, String patientId) {
        if (!SUPPORTED_TYPES.contains(resourceType)) {
            return Map.of(
                "resourceType", "OperationOutcome",
                "issue", List.of(Map.of("severity", "error", "code", "not-supported", "diagnostics", "Unsupported FHIR resource: " + resourceType))
            );
        }
        return Map.of(
            "resourceType", resourceType,
            "id", id,
            "subject", Map.of("reference", "Patient/" + patientId)
        );
    }
}
