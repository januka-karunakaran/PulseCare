package com.hospital.backend.service.ehr;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class FhirPatientEncounterProjectionService {

    public Map<String, Object> projectPatient(String patientId, String callerPatientId, boolean isStaff) {
        if (!isStaff && !patientId.equals(callerPatientId)) {
            throw new SecurityException("Cross-patient FHIR projection denied");
        }
        return Map.of("resourceType", "Patient", "id", patientId);
    }

    public Map<String, Object> projectEncounter(String encounterId, String patientId) {
        return Map.of(
            "resourceType", "Encounter",
            "id", encounterId,
            "subject", Map.of("reference", "Patient/" + patientId)
        );
    }
}
