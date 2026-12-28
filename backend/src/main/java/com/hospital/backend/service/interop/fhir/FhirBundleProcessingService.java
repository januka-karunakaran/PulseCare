package com.hospital.backend.service.interop.fhir;

import com.hospital.backend.dto.interop.BundleProcessingReport;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class FhirBundleProcessingService {

    private static final Set<String> ALLOWED_TYPES = Set.of("collection", "document", "transaction", "batch", "searchset");
    private static final List<String> ORDER_PRIORITY = List.of(
            "Organization", "Practitioner", "Patient", "Encounter",
            "ServiceRequest", "Specimen", "Observation", "DiagnosticReport",
            "Condition", "AllergyIntolerance", "Medication", "MedicationRequest", "Procedure"
    );

    @SuppressWarnings("unchecked")
    public BundleProcessingReport validateAndPlan(Map<String, Object> bundle) {
        List<String> errors = new ArrayList<>();
        if (bundle == null || !"Bundle".equals(bundle.get("resourceType"))) {
            return BundleProcessingReport.builder().valid(false).errors(List.of("resourceType must be Bundle")).build();
        }
        String bundleType = bundle.get("type") instanceof String s ? s : null;
        if (bundleType == null || !ALLOWED_TYPES.contains(bundleType)) {
            errors.add("Unsupported or missing Bundle.type: " + bundleType);
        }
        Object rawEntries = bundle.get("entry");
        if (!(rawEntries instanceof List<?> entries) || entries.isEmpty()) {
            errors.add("Bundle.entry must be a non-empty array");
            return BundleProcessingReport.builder().valid(false).bundleType(bundleType).errors(errors).build();
        }

        List<String> resourceTypes = new ArrayList<>();
        Set<String> presentRefs = new HashSet<>();
        for (int i = 0; i < entries.size(); i++) {
            Object item = entries.get(i);
            if (!(item instanceof Map<?, ?> entryMap)) {
                errors.add("Entry[" + i + "] is not an object");
                continue;
            }
            Object fullUrl = entryMap.get("fullUrl");
            if (fullUrl instanceof String fu && !fu.isBlank()) {
                presentRefs.add(fu);
            }
            Object rawRes = entryMap.get("resource");
            if (!(rawRes instanceof Map<?, ?> resMap) || !(resMap.get("resourceType") instanceof String rt) || rt.isBlank()) {
                errors.add("Entry[" + i + "].resource.resourceType is required");
                continue;
            }
            resourceTypes.add(rt);
            if (resMap.get("id") instanceof String id && !id.isBlank()) {
                presentRefs.add(rt + "/" + id);
            }
        }

        if ("document".equals(bundleType) && (resourceTypes.isEmpty() || !"Composition".equals(resourceTypes.get(0)))) {
            errors.add("Document Bundle must start with a Composition resource");
        }

        List<String> ordered = resourceTypes.stream()
                .sorted(Comparator.comparingInt(rt -> {
                    int idx = ORDER_PRIORITY.indexOf(rt);
                    return idx >= 0 ? idx : ORDER_PRIORITY.size();
                }))
                .toList();

        return BundleProcessingReport.builder()
                .valid(errors.isEmpty())
                .bundleType(bundleType)
                .totalEntries(entries.size())
                .processingOrder(errors.isEmpty() ? ordered : List.of())
                .errors(errors)
                .build();
    }
}
