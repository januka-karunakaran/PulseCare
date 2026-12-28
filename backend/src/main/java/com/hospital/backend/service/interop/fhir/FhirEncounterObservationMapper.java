package com.hospital.backend.service.interop.fhir;

import com.hospital.backend.model.ClinicalEncounter;
import com.hospital.backend.model.ClinicalObservation;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class FhirEncounterObservationMapper {

    public Map<String, Object> toFhirEncounter(ClinicalEncounter encounter) {
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("resourceType", "Encounter");
        res.put("id", encounter.getId());
        res.put("status", encounter.getStatus() != null ? encounter.getStatus().name().toLowerCase() : "unknown");
        res.put("class", Map.of(
                "system", "http://terminology.hl7.org/CodeSystem/v3-ActCode",
                "code", encounter.getEncounterType() != null ? encounter.getEncounterType().name() : "AMB"
        ));
        res.put("subject", Map.of("reference", "Patient/" + encounter.getPatientId()));
        if (encounter.getDoctorId() != null) {
            res.put("participant", List.of(Map.of(
                    "individual", Map.of("reference", "Practitioner/" + encounter.getDoctorId())
            )));
        }
        Map<String, Object> period = new LinkedHashMap<>();
        if (encounter.getVisitStartedAt() != null) period.put("start", encounter.getVisitStartedAt().toString());
        if (encounter.getVisitCompletedAt() != null) period.put("end", encounter.getVisitCompletedAt().toString());
        if (!period.isEmpty()) res.put("period", period);
        return res;
    }

    public Map<String, Object> toFhirObservation(ClinicalObservation obs) {
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("resourceType", "Observation");
        res.put("id", obs.getId());
        res.put("status", "final");
        res.put("category", List.of(Map.of(
                "coding", List.of(Map.of(
                        "system", "http://terminology.hl7.org/CodeSystem/observation-category",
                        "code", "vital-signs"
                ))
        )));
        res.put("subject", Map.of("reference", "Patient/" + obs.getPatientId()));
        if (obs.getEncounterId() != null) {
            res.put("encounter", Map.of("reference", "Encounter/" + obs.getEncounterId()));
        }
        if (obs.getObservedAt() != null) {
            res.put("effectiveDateTime", obs.getObservedAt().toString());
        }
        List<Map<String, Object>> components = new ArrayList<>();
        if (obs.getHeartRate() != null) {
            components.add(component("heart-rate", obs.getHeartRate().doubleValue(), "/min"));
        }
        if (obs.getTemperature() != null) {
            components.add(component("body-temperature", obs.getTemperature(), "Cel"));
        }
        if (obs.getOxygenSaturation() != null) {
            components.add(component("oxygen-saturation", obs.getOxygenSaturation().doubleValue(), "%"));
        }
        if (!components.isEmpty()) {
            res.put("component", components);
        }
        return res;
    }

    private Map<String, Object> component(String code, Double value, String unit) {
        return Map.of(
                "code", Map.of("text", code),
                "valueQuantity", Map.of("value", value, "unit", unit)
        );
    }
}
