package com.hospital.backend.service.interop.fhir;

import com.hospital.backend.enums.LabResultWorkflowStatus;
import com.hospital.backend.model.LabResult;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class FhirDiagnosticReportMapper {

    public Map<String, Object> toFhirDiagnosticReport(LabResult result) {
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("resourceType", "DiagnosticReport");
        res.put("id", result.getId());
        res.put("status", mapWorkflowStatus(result.getWorkflowStatus()));
        res.put("category", List.of(Map.of("coding", List.of(Map.of(
                "system", "http://terminology.hl7.org/CodeSystem/v2-0074",
                "code", "LAB"
        )))));
        res.put("code", Map.of("coding", List.of(Map.of(
                "code", result.getTestCode() != null ? result.getTestCode() : "UNKNOWN",
                "display", result.getTestName() != null ? result.getTestName() : "Laboratory Test"
        ))));
        res.put("subject", Map.of("reference", "Patient/" + result.getPatientId()));
        if (result.getLabOrderId() != null) {
            res.put("basedOn", List.of(Map.of("reference", "ServiceRequest/" + result.getLabOrderId())));
        }
        if (result.getSpecimenId() != null) {
            res.put("specimen", List.of(Map.of("reference", "Specimen/" + result.getSpecimenId())));
        }
        if (result.getReleasedAt() != null) {
            res.put("issued", result.getReleasedAt().toString());
        }
        String performerId = result.getAuthorizedByUserId() != null
                ? result.getAuthorizedByUserId()
                : result.getVerifiedByUserId();
        if (performerId != null) {
            res.put("resultsInterpreter", List.of(Map.of("reference", "Practitioner/" + performerId)));
        }
        if (result.getResultValue() != null) {
            res.put("conclusion", result.getTestCode() + ": " + result.getResultValue()
                    + (result.getUnit() != null ? " " + result.getUnit() : ""));
        }
        return res;
    }

    private String mapWorkflowStatus(LabResultWorkflowStatus status) {
        if (status == null) return "registered";
        return switch (status) {
            case RELEASED -> "final";
            case VERIFIED -> "preliminary";
            case CORRECTED -> "amended";
            case DRAFT, ENTERED -> "registered";
        };
    }
}
