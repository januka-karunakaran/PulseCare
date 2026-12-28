package com.hospital.backend.service.interop.fhir;

import com.hospital.backend.model.Prescription;
import com.hospital.backend.model.ehr.EhrAllergyRecord;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class FhirMedicationAllergyMapper {

    public Map<String, Object> toFhirMedication(String medicineName) {
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("resourceType", "Medication");
        res.put("code", Map.of("text", medicineName != null ? medicineName : "UNSPECIFIED"));
        res.put("status", "active");
        return res;
    }

    public Map<String, Object> toFhirMedicationRequest(Prescription prescription) {
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("resourceType", "MedicationRequest");
        res.put("id", prescription.getId());
        res.put("status", "active");
        res.put("intent", "order");
        res.put("subject", Map.of("reference", "Patient/" + prescription.getPatientId()));
        if (prescription.getDoctorId() != null) {
            res.put("requester", Map.of("reference", "Practitioner/" + prescription.getDoctorId()));
        }
        String primaryMed = (prescription.getMedicines() != null && !prescription.getMedicines().isEmpty())
                ? String.join(", ", prescription.getMedicines())
                : "UNSPECIFIED";
        res.put("medicationCodeableConcept", Map.of("text", primaryMed));
        if (prescription.getDosageInstructions() != null) {
            res.put("dosageInstruction", List.of(Map.of("text", prescription.getDosageInstructions())));
        }
        return res;
    }

    public Map<String, Object> toFhirAllergyIntolerance(EhrAllergyRecord allergy) {
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("resourceType", "AllergyIntolerance");
        res.put("id", allergy.getId());
        res.put("patient", Map.of("reference", "Patient/" + allergy.getPatientId()));
        res.put("verificationStatus", Map.of("text", allergy.getVerificationStatus() != null ? allergy.getVerificationStatus() : "UNVERIFIED"));
        res.put("code", Map.of("text", allergy.isNoKnownAllergiesConfirmed()
                ? "No Known Allergies"
                : (allergy.getSubstance() != null ? allergy.getSubstance() : "UNSPECIFIED")));
        if (allergy.getReaction() != null) {
            res.put("reaction", List.of(Map.of(
                    "manifestation", List.of(Map.of("text", allergy.getReaction())),
                    "severity", allergy.getSeverity() != null ? allergy.getSeverity().toLowerCase() : "unknown"
            )));
        }
        return res;
    }
}
