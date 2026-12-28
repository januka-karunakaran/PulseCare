package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lis.LisEnterResultRequest;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.LabOrderStatus;
import com.hospital.backend.enums.LabResultInterpretation;
import com.hospital.backend.enums.LabResultWorkflowStatus;
import com.hospital.backend.enums.SpecimenStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.LabOrder;
import com.hospital.backend.model.LabResult;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.model.LabTestDefinition;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.LisDomainConstants;
import com.hospital.backend.repository.LabOrderRepository;
import com.hospital.backend.repository.LabResultRepository;
import com.hospital.backend.repository.LabSpecimenRepository;
import com.hospital.backend.repository.LabTestDefinitionRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class LisResultEntryService {

    private final LabOrderRepository orderRepository;
    private final LabSpecimenRepository specimenRepository;
    private final LabTestDefinitionRepository testDefinitionRepository;
    private final LabResultRepository resultRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    public LabResult enterResult(String orderId, LisEnterResultRequest request) {
        LabOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Lab order not found: " + orderId));
        if (order.getStatus() == LabOrderStatus.CANCELLED) {
            throw new BadRequestException("Cannot enter results for a CANCELLED lab order");
        }
        LabSpecimen specimen = specimenRepository.findById(request.getSpecimenId())
                .orElseThrow(() -> new ResourceNotFoundException("Specimen not found: " + request.getSpecimenId()));
        if (!order.getId().equals(specimen.getLabOrderId()) || !order.getPatientId().equals(specimen.getPatientId())) {
            throw new BadRequestException("Specimen does not belong to the specified lab order and patient");
        }
        if (specimen.getCollectionStatus() == SpecimenStatus.REJECTED
                || specimen.getCollectionStatus() == SpecimenStatus.RECOLLECTED
                || specimen.getCollectionStatus() == SpecimenStatus.PENDING) {
            throw new BadRequestException("Cannot enter results for specimen in status: " + specimen.getCollectionStatus());
        }

        String code = request.getTestCode().trim().toUpperCase();
        boolean ordered = order.getOrderedTests().stream()
                .anyMatch(t -> code.equalsIgnoreCase(t.getTestCode()));
        if (!ordered) {
            throw new BadRequestException("Test " + code + " is not part of lab order " + order.getOrderNumber());
        }
        LabTestDefinition testDef = testDefinitionRepository.findByTestCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Lab test definition not found: " + code));

        String resultType = request.getResultType().trim().toUpperCase();
        if ("NUMERIC".equals(resultType)) {
            if (request.getNumericValue() == null) {
                throw new BadRequestException("numericValue is required for NUMERIC resultType");
            }
            if ((request.getUnit() == null || request.getUnit().isBlank())
                    && (testDef.getDefaultUnit() == null || testDef.getDefaultUnit().isBlank())) {
                throw new BadRequestException("unit is required for NUMERIC result");
            }
        } else if ("TEXT".equals(resultType)) {
            if (request.getTextValue() == null || request.getTextValue().isBlank()) {
                throw new BadRequestException("textValue is required for TEXT resultType");
            }
        } else {
            throw new BadRequestException("Unsupported resultType: " + resultType);
        }

        String resolvedUnit = request.getUnit() != null && !request.getUnit().isBlank()
                ? request.getUnit().trim()
                : testDef.getDefaultUnit();
        User actor = authz.getCurrentUser();
        Instant now = Instant.now();

        LabResult saved = resultRepository.save(LabResult.builder()
                .labOrderId(order.getId())
                .specimenId(specimen.getId())
                .patientId(order.getPatientId())
                .doctorId(order.getDoctorId())
                .encounterId(order.getEncounterId())
                .processingRecordId(request.getProcessingRecordId())
                .testDefinitionId(testDef.getId())
                .testDefinitionVersion(testDef.getVersion())
                .testCode(testDef.getTestCode())
                .testName(testDef.getTestName())
                .method(request.getMethod())
                .resultType(resultType)
                .numericValue(request.getNumericValue())
                .textValue(request.getTextValue())
                .resultValue("NUMERIC".equals(resultType) ? String.valueOf(request.getNumericValue()) : request.getTextValue())
                .unit(resolvedUnit)
                .referenceRangeStatus(LisDomainConstants.UNAVAILABLE_REFERENCE_RANGE)
                .abnormalFlag("UNASSESSED")
                .interpretation(LabResultInterpretation.NOT_ASSESSED)
                .workflowStatus(LabResultWorkflowStatus.ENTERED)
                .clinicalDisclaimer(LisDomainConstants.CLINICAL_DISCLAIMER)
                .measuredAt(now)
                .enteredByUserId(actor.getId())
                .enteredAt(now)
                .notes(request.getNotes())
                .createdAt(now)
                .updatedAt(now)
                .build());

        auditService.audit(order.getPatientId(), "LabResult", saved.getId(),
                ClinicalAuditAction.LAB_RESULT_ENTERED, "SUCCESS", null,
                "Entered " + code + " result for specimen " + specimen.getSpecimenNumber());
        return saved;
    }
}
