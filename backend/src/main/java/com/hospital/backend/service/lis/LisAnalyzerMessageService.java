package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lis.AnalyzerResultMessageRequest;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.LabResultInterpretation;
import com.hospital.backend.enums.LabResultWorkflowStatus;
import com.hospital.backend.enums.SpecimenStatus;
import com.hospital.backend.model.LabResult;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.model.lis.AnalyzerMessageRecord;
import com.hospital.backend.model.lis.LisDomainConstants;
import com.hospital.backend.repository.LabResultRepository;
import com.hospital.backend.repository.LabSpecimenRepository;
import com.hospital.backend.repository.lis.AnalyzerMessageRecordRepository;
import com.hospital.backend.service.ClinicalAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LisAnalyzerMessageService {

    private final AnalyzerMessageRecordRepository messageRepository;
    private final LabSpecimenRepository specimenRepository;
    private final LabResultRepository resultRepository;
    private final ClinicalAuditService auditService;

    public AnalyzerMessageRecord processMessage(AnalyzerResultMessageRequest request) {
        String controlId = request.getMessageControlId().trim();
        Optional<AnalyzerMessageRecord> existing = messageRepository.findByMessageControlId(controlId);
        if (existing.isPresent()) {
            AnalyzerMessageRecord dup = existing.get();
            return AnalyzerMessageRecord.builder()
                    .id(dup.getId())
                    .messageControlId(dup.getMessageControlId())
                    .instrumentId(dup.getInstrumentId())
                    .specimenBarcode(dup.getSpecimenBarcode())
                    .patientId(dup.getPatientId())
                    .testCode(dup.getTestCode())
                    .measuredValue(dup.getMeasuredValue())
                    .unit(dup.getUnit())
                    .processingState("DUPLICATE_IGNORED")
                    .createdResultId(dup.getCreatedResultId())
                    .receivedAt(dup.getReceivedAt())
                    .build();
        }

        Instant now = Instant.now();
        String barcode = request.getSpecimenBarcode().trim().toUpperCase();
        Optional<LabSpecimen> specimenOpt = specimenRepository.findByBarcodeValue(barcode);
        if (specimenOpt.isEmpty()) {
            return saveRejected(controlId, request, null, "Specimen not found for barcode: " + barcode, now);
        }
        LabSpecimen specimen = specimenOpt.get();
        if (request.getExpectedPatientId() != null && !request.getExpectedPatientId().isBlank()
                && !request.getExpectedPatientId().equals(specimen.getPatientId())) {
            return saveRejected(controlId, request, specimen.getPatientId(),
                    "Patient ID mismatch between analyzer message and specimen", now);
        }
        if (specimen.getCollectionStatus() == SpecimenStatus.REJECTED
                || specimen.getCollectionStatus() == SpecimenStatus.RECOLLECTED
                || specimen.getCollectionStatus() == SpecimenStatus.PENDING) {
            return saveRejected(controlId, request, specimen.getPatientId(),
                    "Specimen status not eligible for analyzer import: " + specimen.getCollectionStatus(), now);
        }
        if (request.getNumericValue() == null && (request.getTextValue() == null || request.getTextValue().isBlank())) {
            return saveRejected(controlId, request, specimen.getPatientId(), "Missing numericValue or textValue", now);
        }

        String resultType = request.getNumericValue() != null ? "NUMERIC" : "TEXT";
        String valStr = request.getNumericValue() != null ? String.valueOf(request.getNumericValue()) : request.getTextValue();
        LabResult result = resultRepository.save(LabResult.builder()
                .labOrderId(specimen.getLabOrderId())
                .specimenId(specimen.getId())
                .patientId(specimen.getPatientId())
                .encounterId(specimen.getEncounterId())
                .testCode(request.getTestCode().trim().toUpperCase())
                .testName(request.getTestCode().trim().toUpperCase())
                .method("ANALYZER:" + request.getInstrumentId().trim())
                .resultType(resultType)
                .numericValue(request.getNumericValue())
                .textValue(request.getTextValue())
                .resultValue(valStr)
                .unit(request.getUnit())
                .referenceRangeStatus(LisDomainConstants.UNAVAILABLE_REFERENCE_RANGE)
                .abnormalFlag("UNASSESSED")
                .interpretation(LabResultInterpretation.NOT_ASSESSED)
                .workflowStatus(LabResultWorkflowStatus.ENTERED)
                .clinicalDisclaimer(LisDomainConstants.CLINICAL_DISCLAIMER)
                .measuredAt(now)
                .enteredByUserId("ANALYZER:" + request.getInstrumentId().trim())
                .enteredAt(now)
                .createdAt(now)
                .updatedAt(now)
                .build());

        AnalyzerMessageRecord saved = messageRepository.save(AnalyzerMessageRecord.builder()
                .messageControlId(controlId)
                .instrumentId(request.getInstrumentId().trim())
                .specimenBarcode(barcode)
                .patientId(specimen.getPatientId())
                .testCode(request.getTestCode().trim().toUpperCase())
                .measuredValue(valStr)
                .unit(request.getUnit())
                .processingState("PROCESSED")
                .createdResultId(result.getId())
                .receivedAt(now)
                .build());

        auditService.audit(specimen.getPatientId(), "AnalyzerMessageRecord", saved.getId(),
                ClinicalAuditAction.LIS_ANALYZER_MESSAGE_PROCESSED, "SUCCESS", null,
                "Imported unverified analyzer result " + result.getId() + " (awaiting verification)");
        return saved;
    }

    public List<AnalyzerMessageRecord> getRecentMessages() {
        return messageRepository.findTop50ByOrderByReceivedAtDesc();
    }

    private AnalyzerMessageRecord saveRejected(String controlId, AnalyzerResultMessageRequest req,
                                               String patientId, String error, Instant now) {
        return messageRepository.save(AnalyzerMessageRecord.builder()
                .messageControlId(controlId)
                .instrumentId(req.getInstrumentId().trim())
                .specimenBarcode(req.getSpecimenBarcode().trim().toUpperCase())
                .patientId(patientId)
                .testCode(req.getTestCode().trim().toUpperCase())
                .processingState("REJECTED")
                .errorMessage(error)
                .receivedAt(now)
                .build());
    }
}
