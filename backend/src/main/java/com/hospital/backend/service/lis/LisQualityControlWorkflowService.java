package com.hospital.backend.service.lis;

import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.lis.LisQcStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.LabTestDefinition;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.LabQualityControlRecord;
import com.hospital.backend.repository.LabTestDefinitionRepository;
import com.hospital.backend.repository.lis.LabQualityControlRecordRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LisQualityControlWorkflowService {

    private final LabQualityControlRecordRepository qcRepository;
    private final LabTestDefinitionRepository testDefinitionRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    public LabQualityControlRecord approveQc(String qcId) {
        LabQualityControlRecord qc = qcRepository.findById(qcId)
                .orElseThrow(() -> new ResourceNotFoundException("QC record not found: " + qcId));
        if (qc.getQcStatus() != LisQcStatus.PENDING) {
            throw new BadRequestException("Only PENDING QC records within acceptable bounds can be approved; current: " + qc.getQcStatus());
        }
        User actor = authz.getCurrentUser();
        Instant now = Instant.now();
        qc.setQcStatus(LisQcStatus.PASSED);
        qc.setApprovedByUserId(actor.getId());
        qc.setApprovedAt(now);
        LabQualityControlRecord saved = qcRepository.save(qc);
        auditService.audit(null, "LabQualityControlRecord", saved.getId(),
                ClinicalAuditAction.LIS_QC_APPROVED, "SUCCESS", null,
                "Approved QC for " + saved.getTestCode());
        return saved;
    }

    public boolean isReleaseAllowedForTest(String testCode) {
        if (testCode == null || testCode.isBlank()) {
            return true;
        }
        Optional<LabTestDefinition> defOpt = testDefinitionRepository.findByTestCode(testCode.trim().toUpperCase());
        if (defOpt.isEmpty() || !defOpt.get().isRequiresQc()) {
            return true;
        }
        Optional<LabQualityControlRecord> latestOpt = qcRepository
                .findFirstByTestCodeOrderByPerformedAtDesc(testCode.trim().toUpperCase());
        if (latestOpt.isEmpty()) {
            return false;
        }
        LabQualityControlRecord latest = latestOpt.get();
        if (latest.getQcStatus() != LisQcStatus.PASSED) {
            return false;
        }
        return latest.getExpiresAt() == null || latest.getExpiresAt().isAfter(Instant.now());
    }

    public void assertReleaseAllowedForTest(String testCode) {
        if (!isReleaseAllowedForTest(testCode)) {
            throw new BadRequestException("Result release blocked: required Quality Control for test "
                    + testCode + " is failed, expired, or unavailable");
        }
    }
}
