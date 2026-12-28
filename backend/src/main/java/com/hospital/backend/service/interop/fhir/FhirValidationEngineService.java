package com.hospital.backend.service.interop.fhir;

import com.hospital.backend.dto.interop.BundleProcessingReport;
import com.hospital.backend.enums.interop.FhirValidationOutcome;
import com.hospital.backend.model.interop.FhirValidationResult;
import com.hospital.backend.repository.interop.FhirValidationResultRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class FhirValidationEngineService {

    public static final String PROFILE_VERSION = "pulsecare-fhir-r4-v1";
    private static final Set<String> SUPPORTED_TYPES = Set.of(
            "Patient", "Practitioner", "Organization", "Encounter",
            "Observation", "Condition", "AllergyIntolerance",
            "Medication", "MedicationRequest", "ServiceRequest",
            "Specimen", "DiagnosticReport", "Procedure", "Bundle"
    );

    private final FhirBundleProcessingService bundleService;
    private final FhirValidationResultRepository validationRepository;

    public FhirValidationResult validate(Map<String, Object> resource) {
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        Instant now = Instant.now();

        if (resource == null || !(resource.get("resourceType") instanceof String rt) || rt.isBlank()) {
            return saveResult("UNKNOWN", FhirValidationOutcome.INVALID, List.of("Missing resourceType"), warnings, now);
        }
        if (!SUPPORTED_TYPES.contains(rt)) {
            return saveResult(rt, FhirValidationOutcome.UNSUPPORTED,
                    List.of("Unsupported FHIR resourceType: " + rt), warnings, now);
        }

        switch (rt) {
            case "Patient" -> {
                if (resource.get("identifier") == null && resource.get("name") == null) {
                    errors.add("Patient requires at least identifier or name");
                }
            }
            case "Observation" -> {
                requireField(resource, "status", rt, errors);
                requireField(resource, "code", rt, errors);
                requireReference(resource, "subject", rt, errors);
            }
            case "DiagnosticReport" -> {
                requireField(resource, "status", rt, errors);
                requireField(resource, "code", rt, errors);
                requireReference(resource, "subject", rt, errors);
            }
            case "ServiceRequest", "MedicationRequest" -> {
                requireField(resource, "status", rt, errors);
                requireField(resource, "intent", rt, errors);
                requireReference(resource, "subject", rt, errors);
            }
            case "Specimen" -> requireReference(resource, "subject", rt, errors);
            case "Encounter" -> {
                requireField(resource, "status", rt, errors);
                requireReference(resource, "subject", rt, errors);
            }
            case "AllergyIntolerance" -> requireReference(resource, "patient", rt, errors);
            case "Bundle" -> {
                BundleProcessingReport report = bundleService.validateAndPlan(resource);
                errors.addAll(report.getErrors());
            }
            default -> warnings.add("Minimal structural check applied for " + rt);
        }

        warnings.add("Terminology validation not executed in structural engine; profile=" + PROFILE_VERSION);
        FhirValidationOutcome outcome = errors.isEmpty()
                ? FhirValidationOutcome.STRUCTURALLY_VALID
                : FhirValidationOutcome.INVALID;
        return saveResult(rt, outcome, errors, warnings, now);
    }

    private void requireField(Map<String, Object> resource, String field, String rt, List<String> errors) {
        if (resource.get(field) == null) {
            errors.add(rt + "." + field + " is required");
        }
    }

    private void requireReference(Map<String, Object> resource, String field, String rt, List<String> errors) {
        Object val = resource.get(field);
        if (!(val instanceof Map<?, ?> refMap) || !(refMap.get("reference") instanceof String refStr) || !refStr.contains("/")) {
            errors.add(rt + "." + field + ".reference must be in ResourceType/id format");
        }
    }

    private FhirValidationResult saveResult(String rt, FhirValidationOutcome outcome,
                                            List<String> errors, List<String> warnings, Instant now) {
        return validationRepository.save(FhirValidationResult.builder()
                .resourceType(rt)
                .profileVersion(PROFILE_VERSION)
                .outcome(outcome)
                .errors(errors)
                .warnings(warnings)
                .validatedAt(now)
                .build());
    }
}
