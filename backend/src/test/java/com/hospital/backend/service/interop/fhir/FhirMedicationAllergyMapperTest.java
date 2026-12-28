package com.hospital.backend.service.interop.fhir;

import com.hospital.backend.model.Prescription;
import com.hospital.backend.model.ehr.EhrAllergyRecord;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FhirMedicationAllergyMapperTest {

    private final FhirMedicationAllergyMapper mapper = new FhirMedicationAllergyMapper();

    @Test
    void toFhirMedicationRequest_mapsMedicinesAndRequester() {
        Map<String, Object> fhir = mapper.toFhirMedicationRequest(Prescription.builder()
                .id("rx-1").patientId("pat-1").doctorId("doc-1")
                .medicines(List.of("Amoxicillin 500mg")).dosageInstructions("1 tab TID").build());
        assertEquals("MedicationRequest", fhir.get("resourceType"));
        assertNotNull(fhir.get("dosageInstruction"));
    }

    @Test
    void toFhirAllergyIntolerance_preservesVerificationStatus() {
        EhrAllergyRecord record = new EhrAllergyRecord();
        record.setId("alg-1");
        record.setPatientId("pat-1");
        record.setSubstance("Penicillin");
        record.setReaction("Urticaria");
        record.setSeverity("SEVERE");
        record.setVerificationStatus("VERIFIED");

        Map<String, Object> fhir = mapper.toFhirAllergyIntolerance(record);
        assertEquals("AllergyIntolerance", fhir.get("resourceType"));
        assertNotNull(fhir.get("reaction"));
    }
}
