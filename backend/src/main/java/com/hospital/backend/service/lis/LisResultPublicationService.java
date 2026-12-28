package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lis.LisEnterResultRequest;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.LabResultInterpretation;
import com.hospital.backend.enums.LabResultWorkflowStatus;
import com.hospital.backend.enums.Role;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.LabResult;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.LabResultVerificationRecord;
import com.hospital.backend.model.lis.LisDomainConstants;
import com.hospital.backend.repository.LabResultRepository;
import com.hospital.backend.repository.lis.LabResultVerificationRecordRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class LisResultPublicationService {

    private static final Set<Role> AUTHORIZER_ROLES = EnumSet.of(Role.ADMIN, Role.DOCTOR);

    private final LabResultRepository resultRepository;
    private final LabResultVerificationRecordRepository verificationRepository;
    private final LisQualityControlWorkflowService qcWorkflowService;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    public LabResult authorizeAndRelease(String resultId, String notes) {
        User actor = authz.getCurrentUser();
        if (!AUTHORIZER_ROLES.contains(actor.getRole())) {
            throw new AccessDeniedException("Only ADMIN or DOCTOR may authorize and release lab results");
        }
        LabResult result = resultRepository.findById(resultId)
                .orElseThrow(() -> new ResourceNotFoundException("Lab result not found: " + resultId));
        if (result.getWorkflowStatus() != LabResultWorkflowStatus.VERIFIED) {
            throw new BadRequestException("Result must be VERIFIED before release; current status: " + result.getWorkflowStatus());
        }
        qcWorkflowService.assertReleaseAllowedForTest(result.getTestCode());
        Instant now = Instant.now();
        result.setAuthorizedByUserId(actor.getId());
        result.setAuthorizedAt(now);
        result.setReleasedByUserId(actor.getId());
        result.setReleasedAt(now);
        result.setWorkflowStatus(LabResultWorkflowStatus.RELEASED);
        result.setUpdatedAt(now);
        LabResult saved = resultRepository.save(result);

        verificationRepository.save(LabResultVerificationRecord.builder()
                .labResultId(saved.getId())
                .patientId(saved.getPatientId())
                .stage("RELEASED")
                .actorUserId(actor.getId())
                .notes(notes)
                .occurredAt(now)
                .build());
        auditService.audit(saved.getPatientId(), "LabResult", saved.getId(),
                ClinicalAuditAction.LAB_RESULT_RELEASED, "SUCCESS", null,
                "Authorized and released result " + saved.getTestCode());
        return saved;
    }

    public LabResult amendPublishedResult(String resultId, LisEnterResultRequest amendedRequest, String amendmentReason) {
        User actor = authz.getCurrentUser();
        if (!AUTHORIZER_ROLES.contains(actor.getRole())) {
            throw new AccessDeniedException("Only ADMIN or DOCTOR may amend published lab results");
        }
        if (amendmentReason == null || amendmentReason.isBlank()) {
            throw new BadRequestException("Amendment reason is required");
        }
        LabResult original = resultRepository.findById(resultId)
                .orElseThrow(() -> new ResourceNotFoundException("Lab result not found: " + resultId));
        if (original.getWorkflowStatus() != LabResultWorkflowStatus.RELEASED) {
            throw new BadRequestException("Only RELEASED results can be amended; current status: " + original.getWorkflowStatus());
        }
        Instant now = Instant.now();
        original.setWorkflowStatus(LabResultWorkflowStatus.CORRECTED);
        original.setUpdatedAt(now);
        resultRepository.save(original);

        String resultType = amendedRequest.getResultType().trim().toUpperCase();
        LabResult amended = resultRepository.save(LabResult.builder()
                .labOrderId(original.getLabOrderId())
                .specimenId(original.getSpecimenId())
                .patientId(original.getPatientId())
                .doctorId(original.getDoctorId())
                .encounterId(original.getEncounterId())
                .testDefinitionId(original.getTestDefinitionId())
                .testDefinitionVersion(original.getTestDefinitionVersion())
                .testCode(original.getTestCode())
                .testName(original.getTestName())
                .method(amendedRequest.getMethod() != null ? amendedRequest.getMethod() : original.getMethod())
                .resultType(resultType)
                .numericValue(amendedRequest.getNumericValue())
                .textValue(amendedRequest.getTextValue())
                .resultValue("NUMERIC".equals(resultType) ? String.valueOf(amendedRequest.getNumericValue()) : amendedRequest.getTextValue())
                .unit(amendedRequest.getUnit() != null ? amendedRequest.getUnit() : original.getUnit())
                .interpretation(LabResultInterpretation.NOT_ASSESSED)
                .workflowStatus(LabResultWorkflowStatus.ENTERED)
                .correctedResultId(original.getId())
                .correctionReason(amendmentReason.trim())
                .revision((original.getRevision() != null ? original.getRevision() : 1) + 1)
                .clinicalDisclaimer(LisDomainConstants.CLINICAL_DISCLAIMER)
                .enteredByUserId(actor.getId())
                .enteredAt(now)
                .createdAt(now)
                .updatedAt(now)
                .build());

        verificationRepository.save(LabResultVerificationRecord.builder()
                .labResultId(original.getId())
                .patientId(original.getPatientId())
                .stage("AMENDED")
                .actorUserId(actor.getId())
                .notes("Superseded by revision " + amended.getRevision() + ": " + amendmentReason.trim())
                .occurredAt(now)
                .build());
        auditService.audit(original.getPatientId(), "LabResult", amended.getId(),
                ClinicalAuditAction.LAB_RESULT_CORRECTED, "SUCCESS", null,
                "Amended result " + original.getId() + ": " + amendmentReason.trim());
        return amended;
    }

    public List<LabResultVerificationRecord> getPublicationHistory(String resultId) {
        return verificationRepository.findByLabResultIdOrderByOccurredAtDesc(resultId);
    }
}
