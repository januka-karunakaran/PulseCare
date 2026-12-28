package com.hospital.backend.controller.ehr;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ehr/fhir/r4")
public class FhirR4CapabilityController {

    @GetMapping("/metadata")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE')")
    public ResponseEntity<Map<String, Object>> capabilityStatement() {
        return ResponseEntity.ok(Map.of(
            "resourceType", "CapabilityStatement",
            "fhirVersion", "4.0.1",
            "externalExchange", "NOT_CONFIGURED",
            "supportedResources", List.of(
                "Patient", "Practitioner", "Organization", "Encounter",
                "Observation", "Condition", "AllergyIntolerance",
                "Medication", "MedicationRequest", "ServiceRequest",
                "Specimen", "DiagnosticReport", "Procedure",
                "DocumentReference", "Composition", "Consent", "Provenance", "AuditEvent", "Bundle"
            )
        ));
    }
}
