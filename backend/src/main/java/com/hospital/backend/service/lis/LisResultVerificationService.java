package com.hospital.backend.service.lis;

import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.LabResultWorkflowStatus;
import com.hospital.backend.enums.Role;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.LabResult;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.LabResultVerificationRecord;
import com.hospital.backend.repository.LabResultRepository;
import com.hospital.backend.repository.lis.LabResultVerificationRecordRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class LisResultVerificationService {

    private static final Set<Role> VERIFIER_ROLES = EnumSet.of(Role.ADMIN, Role.DOCTOR, Role.LAB_TECH);

    private final LabResultRepository resultRepository;
    private final LabResultVerificationRecordRepository verificationRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    public LabResult verifyResult(String resultId, String notes) {
        User actor = authz.getCurrentUser();
        if (!VERIFIER_ROLES.contains(actor.getRole())) {
            throw new AccessDeniedException("User role " + actor.getRole() + " is not authorized to verify lab results");
        }
        LabResult result = resultRepository.findById(resultId)
                .orElseThrow(() -> new ResourceNotFoundException("Lab result not found: " + resultId));
        if (result.getWorkflowStatus() != LabResultWorkflowStatus.ENTERED) {
            throw new BadRequestException("Only ENTERED results can be verified; current status: " + result.getWorkflowStatus());
        }
        Instant now = Instant.now();
        result.setWorkflowStatus(LabResultWorkflowStatus.VERIFIED);
        result.setVerifiedByUserId(actor.getId());
        result.setVerifiedAt(now);
        result.setUpdatedAt(now);
        LabResult saved = resultRepository.save(result);

        verificationRepository.save(LabResultVerificationRecord.builder()
                .labResultId(saved.getId())
                .patientId(saved.getPatientId())
                .stage("VERIFIED")
                .actorUserId(actor.getId())
                .notes(notes)
                .occurredAt(now)
                .build());
        auditService.audit(saved.getPatientId(), "LabResult", saved.getId(),
                ClinicalAuditAction.LAB_RESULT_VERIFIED, "SUCCESS", null,
                "Verified result " + saved.getTestCode());
        return saved;
    }
}
