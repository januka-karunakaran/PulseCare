package com.hospital.backend.service.interop.fhir;

import com.hospital.backend.enums.interop.ExchangeDirection;
import com.hospital.backend.enums.interop.IntegrationTransactionStatus;
import com.hospital.backend.model.interop.FhirExchangeRecord;
import com.hospital.backend.repository.interop.FhirExchangeRecordRepository;
import com.hospital.backend.repository.interop.IntegrationTransactionRepository;
import com.hospital.backend.service.interop.IntegrationTransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class IdempotentFhirImportService {

    private final FhirImportService importService;
    private final FhirExchangeRecordRepository exchangeRepository;
    private final IntegrationTransactionRepository transactionRepository;
    private final IntegrationTransactionService transactionService;

    public FhirExchangeRecord importIdempotently(
            String sourceOrganizationId,
            String patientId,
            String idempotencyKey,
            Map<String, Object> resource
    ) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()
                && transactionRepository.findByIdempotencyKey(idempotencyKey.trim()).isPresent()) {
            transactionService.recordTransaction(
                    null, ExchangeDirection.INBOUND, "FHIR_R4",
                    sourceOrganizationId, null,
                    resource.get("resourceType") instanceof String s ? s : "UNKNOWN",
                    IntegrationTransactionStatus.DUPLICATE_IGNORED,
                    "Duplicate idempotencyKey: " + idempotencyKey);
            String extId = resource.get("id") instanceof String s ? s : null;
            String rt = resource.get("resourceType") instanceof String s ? s : null;
            if (extId != null && rt != null) {
                Optional<FhirExchangeRecord> existing = exchangeRepository
                        .findBySourceOrganizationIdAndExternalResourceIdAndResourceType(sourceOrganizationId, extId, rt);
                if (existing.isPresent()) {
                    return existing.get();
                }
            }
        }

        String extId = resource.get("id") instanceof String s ? s : null;
        String rt = resource.get("resourceType") instanceof String s ? s : null;
        if (extId != null && rt != null) {
            Optional<FhirExchangeRecord> existing = exchangeRepository
                    .findBySourceOrganizationIdAndExternalResourceIdAndResourceType(sourceOrganizationId, extId, rt);
            if (existing.isPresent()) {
                transactionService.recordTransaction(
                        null, ExchangeDirection.INBOUND, "FHIR_R4",
                        sourceOrganizationId, null, rt,
                        IntegrationTransactionStatus.DUPLICATE_IGNORED,
                        "Duplicate external resource " + rt + "/" + extId);
                return existing.get();
            }
        }

        FhirExchangeRecord imported = importService.importResource(sourceOrganizationId, patientId, resource);
        transactionService.recordTransaction(
                idempotencyKey != null && !idempotencyKey.isBlank() ? idempotencyKey.trim() : null,
                ExchangeDirection.INBOUND, "FHIR_R4",
                sourceOrganizationId, null, imported.getResourceType(),
                IntegrationTransactionStatus.PROCESSED, null);
        return imported;
    }
}
