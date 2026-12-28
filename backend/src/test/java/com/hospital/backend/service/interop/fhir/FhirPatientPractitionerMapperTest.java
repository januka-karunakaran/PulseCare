package com.hospital.backend.service.interop.fhir;

import com.hospital.backend.model.Doctor;
import com.hospital.backend.model.Patient;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FhirPatientPractitionerMapperTest {

    private final FhirPatientPractitionerMapper mapper = new FhirPatientPractitionerMapper();

    @Test
    void toFhirPatient_preservesIdentifierAndNormalizesGender() {
        Map<String, Object> fhir = mapper.toFhirPatient(Patient.builder()
                .id("pat-1").fullName("Nimal Perera").gender("MALE").build());
        assertEquals("Patient", fhir.get("resourceType"));
        assertEquals("pat-1", fhir.get("id"));
        assertEquals("male", fhir.get("gender"));
    }

    @Test
    void toFhirPractitioner_mapsDoctorFields() {
        Map<String, Object> fhir = mapper.toFhirPractitioner(Doctor.builder()
                .id("doc-1").fullName("Dr. S. Silva").specialization("Cardiology").status("ACTIVE").build());
        assertEquals("Practitioner", fhir.get("resourceType"));
        assertEquals(true, fhir.get("active"));
        assertNotNull(fhir.get("qualification"));
    }
}
