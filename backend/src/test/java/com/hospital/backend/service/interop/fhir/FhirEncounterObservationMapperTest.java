package com.hospital.backend.service.interop.fhir;

import com.hospital.backend.enums.EncounterStatus;
import com.hospital.backend.enums.EncounterType;
import com.hospital.backend.model.ClinicalEncounter;
import com.hospital.backend.model.ClinicalObservation;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FhirEncounterObservationMapperTest {

    private final FhirEncounterObservationMapper mapper = new FhirEncounterObservationMapper();

    @Test
    void toFhirEncounter_mapsPeriodAndReferences() {
        Instant t0 = Instant.parse("2026-12-28T09:00:00Z");
        Map<String, Object> fhir = mapper.toFhirEncounter(ClinicalEncounter.builder()
                .id("enc-1").patientId("pat-1").doctorId("doc-1")
                .encounterType(EncounterType.OUTPATIENT).status(EncounterStatus.COMPLETED)
                .visitStartedAt(t0).build());
        assertEquals("Encounter", fhir.get("resourceType"));
        assertNotNull(fhir.get("period"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void toFhirObservation_mapsVitalComponentsAndTimestamp() {
        Instant t0 = Instant.parse("2026-12-28T09:05:00Z");
        Map<String, Object> fhir = mapper.toFhirObservation(ClinicalObservation.builder()
                .id("obs-1").patientId("pat-1").encounterId("enc-1")
                .observedAt(t0).heartRate(76).oxygenSaturation(98).build());
        assertEquals("Observation", fhir.get("resourceType"));
        assertEquals(t0.toString(), fhir.get("effectiveDateTime"));
        assertEquals(2, ((List<?>) fhir.get("component")).size());
    }
}
