package com.hospital.backend.service.interop.fhir;

import com.hospital.backend.model.Doctor;
import com.hospital.backend.model.Patient;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class FhirPatientPractitionerMapper {

    public Map<String, Object> toFhirPatient(Patient patient) {
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("resourceType", "Patient");
        res.put("id", patient.getId());
        res.put("identifier", List.of(Map.of(
                "system", "urn:pulsecare:patient",
                "value", patient.getId()
        )));
        if (patient.getFullName() != null) {
            res.put("name", List.of(Map.of("text", patient.getFullName())));
        }
        if (patient.getGender() != null) {
            res.put("gender", normalizeFhirGender(patient.getGender()));
        }
        return res;
    }

    public Map<String, Object> toFhirPractitioner(Doctor doctor) {
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("resourceType", "Practitioner");
        res.put("id", doctor.getId());
        res.put("active", "ACTIVE".equalsIgnoreCase(doctor.getStatus()));
        res.put("identifier", List.of(Map.of(
                "system", "urn:pulsecare:practitioner",
                "value", doctor.getId()
        )));
        if (doctor.getFullName() != null) {
            res.put("name", List.of(Map.of("text", doctor.getFullName())));
        }
        if (doctor.getSpecialization() != null) {
            res.put("qualification", List.of(Map.of(
                    "code", Map.of("text", doctor.getSpecialization())
            )));
        }
        return res;
    }

    private String normalizeFhirGender(String gender) {
        String g = gender.trim().toLowerCase();
        return switch (g) {
            case "male", "m" -> "male";
            case "female", "f" -> "female";
            case "other" -> "other";
            default -> "unknown";
        };
    }
}
