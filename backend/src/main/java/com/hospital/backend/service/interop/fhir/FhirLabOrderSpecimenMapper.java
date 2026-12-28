package com.hospital.backend.service.interop.fhir;

import com.hospital.backend.model.LabOrder;
import com.hospital.backend.model.LabSpecimen;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class FhirLabOrderSpecimenMapper {

    public Map<String, Object> toFhirServiceRequest(LabOrder order) {
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("resourceType", "ServiceRequest");
        res.put("id", order.getId());
        res.put("identifier", List.of(Map.of(
                "system", "urn:pulsecare:lab-order",
                "value", order.getOrderNumber() != null ? order.getOrderNumber() : order.getId()
        )));
        res.put("status", order.getStatus() != null ? order.getStatus().name().toLowerCase() : "active");
        res.put("intent", "order");
        res.put("subject", Map.of("reference", "Patient/" + order.getPatientId()));
        if (order.getEncounterId() != null) {
            res.put("encounter", Map.of("reference", "Encounter/" + order.getEncounterId()));
        }
        if (order.getDoctorId() != null) {
            res.put("requester", Map.of("reference", "Practitioner/" + order.getDoctorId()));
        }
        if (order.getOrderedTests() != null && !order.getOrderedTests().isEmpty()) {
            res.put("code", Map.of("coding", order.getOrderedTests().stream()
                    .map(t -> Map.of("code", t.getTestCode(), "display", t.getTestName()))
                    .toList()));
        }
        return res;
    }

    public Map<String, Object> toFhirSpecimen(LabSpecimen specimen) {
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("resourceType", "Specimen");
        res.put("id", specimen.getId());
        List<Map<String, Object>> identifiers = new ArrayList<>();
        if (specimen.getSpecimenNumber() != null) {
            identifiers.add(Map.of("system", "urn:pulsecare:specimen", "value", specimen.getSpecimenNumber()));
        }
        if (specimen.getBarcodeValue() != null) {
            identifiers.add(Map.of("system", "urn:pulsecare:specimen-barcode", "value", specimen.getBarcodeValue()));
        }
        res.put("identifier", identifiers);
        if (specimen.getAccessionNumber() != null) {
            res.put("accessionIdentifier", Map.of("system", "urn:pulsecare:accession", "value", specimen.getAccessionNumber()));
        }
        res.put("status", specimen.getCollectionStatus() != null ? specimen.getCollectionStatus().name().toLowerCase() : "available");
        res.put("type", Map.of("text", specimen.getSpecimenType() != null ? specimen.getSpecimenType() : "UNKNOWN"));
        res.put("subject", Map.of("reference", "Patient/" + specimen.getPatientId()));
        if (specimen.getLabOrderId() != null) {
            res.put("request", List.of(Map.of("reference", "ServiceRequest/" + specimen.getLabOrderId())));
        }
        if (specimen.getCollectedAt() != null) {
            res.put("collection", Map.of("collectedDateTime", specimen.getCollectedAt().toString()));
        }
        return res;
    }
}
