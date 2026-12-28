package com.hospital.backend.service.interop.hl7;

import com.hospital.backend.dto.interop.ParsedHl7Message;
import com.hospital.backend.enums.LabResultWorkflowStatus;
import com.hospital.backend.enums.interop.ExchangeDirection;
import com.hospital.backend.enums.interop.IntegrationTransactionStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.LabResult;
import com.hospital.backend.model.interop.Hl7MessageRecord;
import com.hospital.backend.repository.LabResultRepository;
import com.hospital.backend.repository.interop.Hl7MessageRecordRepository;
import com.hospital.backend.service.ehr.EhrConsentDirectiveService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class Hl7OutboundGenerationService {

    private final LabResultRepository resultRepository;
    private final Hl7MessageParserService parserService;
    private final Hl7MessageRecordRepository messageRepository;
    private final EhrConsentDirectiveService consentService;

    public Hl7MessageRecord generateOruR01(String labResultId, String targetFacility) {
        LabResult result = resultRepository.findById(labResultId)
                .orElseThrow(() -> new ResourceNotFoundException("Lab result not found: " + labResultId));
        if (result.getWorkflowStatus() != LabResultWorkflowStatus.RELEASED) {
            throw new BadRequestException("Only RELEASED lab results may be formatted for outbound HL7 ORU^R01");
        }
        if (!consentService.isSharingPermitted(result.getPatientId())) {
            throw new AccessDeniedException("Outbound HL7 generation denied: patient SHARING consent is not ACTIVE");
        }
        String controlId = "OUT-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
        String raw = String.join("\n",
                "MSH|^~\\&|PULSECARE|MAIN|EXT_SYS|" + (targetFacility != null ? targetFacility : "PARTNER")
                        + "|202612281000||ORU^R01|" + controlId + "|P|2.5.1",
                "PID|1||" + result.getPatientId(),
                "OBR|1||" + result.getLabOrderId() + "|" + result.getTestCode(),
                "OBX|1|" + ("NUMERIC".equalsIgnoreCase(result.getResultType()) ? "NM" : "ST")
                        + "|" + result.getTestCode() + "||" + result.getResultValue() + "|"
                        + (result.getUnit() != null ? result.getUnit() : "")
        );
        ParsedHl7Message validated = parserService.parseAndValidate(raw);
        if (!validated.isValid()) {
            throw new BadRequestException("Generated HL7 failed structural validation: " + validated.getErrors());
        }
        return messageRepository.save(Hl7MessageRecord.builder()
                .direction(ExchangeDirection.OUTBOUND)
                .sourceOrganizationId(targetFacility)
                .messageControlId(controlId)
                .messageType("ORU^R01")
                .hl7Version("2.5.1")
                .patientIdentifier(result.getPatientId())
                .status(IntegrationTransactionStatus.VALIDATED)
                .rawPayload(raw)
                .processedAt(Instant.now())
                .build());
    }
}
