package com.hospital.backend.service.interop.hl7;

import com.hospital.backend.dto.interop.ParsedHl7Message;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.interop.ExchangeDirection;
import com.hospital.backend.enums.interop.IntegrationTransactionStatus;
import com.hospital.backend.model.interop.Hl7MessageRecord;
import com.hospital.backend.repository.interop.Hl7MessageRecordRepository;
import com.hospital.backend.service.ClinicalAuditService;
import com.hospital.backend.service.interop.IntegrationTransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class Hl7InboundProcessingService {

    private final Hl7MessageParserService parserService;
    private final Hl7MessageRecordRepository messageRepository;
    private final IntegrationTransactionService transactionService;
    private final ClinicalAuditService auditService;

    public Hl7MessageRecord processInbound(String sourceOrganizationId, String rawPayload) {
        ParsedHl7Message parsed = parserService.parseAndValidate(rawPayload);
        Instant now = Instant.now();
        if (!parsed.isValid()) {
            Hl7MessageRecord rejected = messageRepository.save(Hl7MessageRecord.builder()
                    .direction(ExchangeDirection.INBOUND)
                    .sourceOrganizationId(sourceOrganizationId)
                    .messageControlId(parsed.getMessageControlId())
                    .messageType(parsed.getMessageType())
                    .hl7Version(parsed.getHl7Version())
                    .status(IntegrationTransactionStatus.REJECTED)
                    .rawPayload(rawPayload)
                    .errorMessage(String.join("; ", parsed.getErrors()))
                    .processedAt(now)
                    .build());
            transactionService.recordTransaction(null, ExchangeDirection.INBOUND, "HL7_V2",
                    sourceOrganizationId, null, parsed.getMessageType(),
                    IntegrationTransactionStatus.REJECTED, rejected.getErrorMessage());
            return rejected;
        }

        Optional<Hl7MessageRecord> existing = messageRepository
                .findBySourceOrganizationIdAndMessageControlId(sourceOrganizationId, parsed.getMessageControlId());
        if (existing.isPresent()) {
            return Hl7MessageRecord.builder()
                    .id(existing.get().getId())
                    .direction(ExchangeDirection.INBOUND)
                    .sourceOrganizationId(sourceOrganizationId)
                    .messageControlId(parsed.getMessageControlId())
                    .messageType(parsed.getMessageType())
                    .status(IntegrationTransactionStatus.DUPLICATE_IGNORED)
                    .processedAt(existing.get().getProcessedAt())
                    .build();
        }

        Hl7MessageRecord saved = messageRepository.save(Hl7MessageRecord.builder()
                .direction(ExchangeDirection.INBOUND)
                .sourceOrganizationId(sourceOrganizationId)
                .messageControlId(parsed.getMessageControlId())
                .messageType(parsed.getMessageType())
                .hl7Version(parsed.getHl7Version())
                .patientIdentifier(parsed.getPatientIdentifier())
                .status(IntegrationTransactionStatus.PROCESSED)
                .rawPayload(rawPayload)
                .processedAt(now)
                .build());
        transactionService.recordTransaction(
                "hl7:" + sourceOrganizationId + ":" + parsed.getMessageControlId(),
                ExchangeDirection.INBOUND, "HL7_V2",
                sourceOrganizationId, null, parsed.getMessageType(),
                IntegrationTransactionStatus.PROCESSED, null);
        auditService.audit(null, "Hl7MessageRecord", saved.getId(),
                ClinicalAuditAction.INTEROP_HL7_PROCESSED, "SUCCESS", null,
                "Processed inbound HL7 " + parsed.getMessageType() + " (" + parsed.getMessageControlId() + ")");
        return saved;
    }

    public List<Hl7MessageRecord> getRecentMessages() {
        return messageRepository.findTop50ByOrderByProcessedAtDesc();
    }
}
