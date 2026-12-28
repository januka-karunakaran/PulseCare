package com.hospital.backend.service.interop.fhir;

import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.interop.ExchangeDirection;
import com.hospital.backend.enums.interop.FhirValidationOutcome;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.User;
import com.hospital.backend.model.interop.FhirExchangeRecord;
import com.hospital.backend.model.interop.FhirValidationResult;
import com.hospital.backend.repository.interop.FhirExchangeRecordRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FhirImportService {

    private final FhirValidationEngineService validationService;
    private final FhirExchangeRecordRepository exchangeRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    public FhirExchangeRecord importResource(String sourceOrganizationId, String patientId, Map<String, Object> resource) {
        FhirValidationResult validation = validationService.validate(resource);
        if (validation.getOutcome() == FhirValidationOutcome.INVALID
                || validation.getOutcome() == FhirValidationOutcome.UNSUPPORTED) {
            throw new BadRequestException("FHIR import rejected (" + validation.getOutcome() + "): "
                    + String.join("; ", validation.getErrors()));
        }
        if (patientId != null && !patientId.isBlank() && resource.get("subject") instanceof Map<?, ?> sub
                && sub.get("reference") instanceof String ref && ref.startsWith("Patient/")) {
            String refPatId = ref.substring("Patient/".length());
            if (!patientId.equals(refPatId)) {
                throw new BadRequestException("Cross-patient reference mismatch: expected Patient/" + patientId);
            }
        }
        User actor = authz.getCurrentUser();
        Instant now = Instant.now();
        String externalId = resource.get("id") instanceof String s ? s : null;
        FhirExchangeRecord saved = exchangeRepository.save(FhirExchangeRecord.builder()
                .direction(ExchangeDirection.INBOUND)
                .sourceOrganizationId(sourceOrganizationId)
                .externalResourceId(externalId)
                .resourceType(validation.getResourceType())
                .patientId(patientId)
                .validationOutcome(validation.getOutcome())
                .payload(resource)
                .actorUserId(actor.getId())
                .occurredAt(now)
                .build());
        auditService.audit(patientId, "FhirExchangeRecord", saved.getId(),
                ClinicalAuditAction.INTEROP_FHIR_IMPORTED, "SUCCESS", null,
                "Imported FHIR " + validation.getResourceType() + " from " + sourceOrganizationId);
        return saved;
    }
}
