package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lis.CreateReferenceRangeRequest;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.lis.LisRuleGovernanceStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.LabReferenceRange;
import com.hospital.backend.repository.lis.LabReferenceRangeRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LisReferenceRangeService {

    private final LabReferenceRangeRepository referenceRangeRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    public LabReferenceRange createDraftRange(CreateReferenceRangeRequest request) {
        if (request.getLowNormal() != null && request.getHighNormal() != null
                && request.getLowNormal() > request.getHighNormal()) {
            throw new BadRequestException("lowNormal cannot exceed highNormal");
        }
        if (request.getAgeMinDays() != null && request.getAgeMaxDays() != null
                && request.getAgeMinDays() > request.getAgeMaxDays()) {
            throw new BadRequestException("ageMinDays cannot exceed ageMaxDays");
        }
        String code = request.getTestCode().trim().toUpperCase();
        int nextVersion = referenceRangeRepository.findByTestCodeOrderByRangeVersionDesc(code).stream()
                .mapToInt(r -> r.getRangeVersion() != null ? r.getRangeVersion() : 0)
                .max()
                .orElse(0) + 1;
        User actor = authz.getCurrentUser();
        Instant now = Instant.now();
        String display = request.getDisplayText();
        if (display == null || display.isBlank()) {
            if (request.getLowNormal() != null && request.getHighNormal() != null) {
                display = request.getLowNormal() + " - " + request.getHighNormal() + " " + request.getUnit().trim();
            } else {
                display = "Configured (" + request.getUnit().trim() + ")";
            }
        }
        LabReferenceRange saved = referenceRangeRepository.save(LabReferenceRange.builder()
                .testCode(code)
                .rangeVersion(nextVersion)
                .governanceStatus(LisRuleGovernanceStatus.DRAFT)
                .sex(request.getSex() != null && !request.getSex().isBlank() ? request.getSex().trim().toUpperCase() : "ALL")
                .ageMinDays(request.getAgeMinDays())
                .ageMaxDays(request.getAgeMaxDays())
                .specimenType(request.getSpecimenType())
                .method(request.getMethod())
                .unit(request.getUnit().trim())
                .lowNormal(request.getLowNormal())
                .highNormal(request.getHighNormal())
                .displayText(display)
                .createdByUserId(actor.getId())
                .createdAt(now)
                .updatedAt(now)
                .build());
        auditService.audit(null, "LabReferenceRange", saved.getId(),
                ClinicalAuditAction.LIS_REFERENCE_RANGE_CREATED, "SUCCESS", null,
                "Created draft reference range v" + nextVersion + " for " + code);
        return saved;
    }

    public LabReferenceRange approveRange(String id) {
        LabReferenceRange range = referenceRangeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reference range not found: " + id));
        User actor = authz.getCurrentUser();
        Instant now = Instant.now();
        range.setGovernanceStatus(LisRuleGovernanceStatus.ACTIVE);
        range.setApprovedByUserId(actor.getId());
        range.setApprovedAt(now);
        range.setUpdatedAt(now);
        return referenceRangeRepository.save(range);
    }

    public LabReferenceRange retireRange(String id) {
        LabReferenceRange range = referenceRangeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reference range not found: " + id));
        range.setGovernanceStatus(LisRuleGovernanceStatus.RETIRED);
        range.setUpdatedAt(Instant.now());
        return referenceRangeRepository.save(range);
    }

    public List<LabReferenceRange> getRangesForTest(String testCode) {
        return referenceRangeRepository.findByTestCodeOrderByRangeVersionDesc(testCode.trim().toUpperCase());
    }

    public Optional<LabReferenceRange> resolveActiveRange(String testCode, String sex, Integer ageDays, String specimenType, String method) {
        if (testCode == null || testCode.isBlank()) {
            return Optional.empty();
        }
        List<LabReferenceRange> active = referenceRangeRepository
                .findByTestCodeAndGovernanceStatusOrderByRangeVersionDesc(testCode.trim().toUpperCase(), LisRuleGovernanceStatus.ACTIVE);
        String normalizedSex = sex != null ? sex.trim().toUpperCase() : "ALL";
        return active.stream()
                .filter(r -> "ALL".equalsIgnoreCase(r.getSex()) || normalizedSex.equalsIgnoreCase(r.getSex()))
                .filter(r -> ageDays == null || ((r.getAgeMinDays() == null || ageDays >= r.getAgeMinDays())
                        && (r.getAgeMaxDays() == null || ageDays <= r.getAgeMaxDays())))
                .filter(r -> r.getSpecimenType() == null || r.getSpecimenType().isBlank()
                        || (specimenType != null && r.getSpecimenType().equalsIgnoreCase(specimenType)))
                .filter(r -> r.getMethod() == null || r.getMethod().isBlank()
                        || (method != null && r.getMethod().equalsIgnoreCase(method)))
                .findFirst();
    }
}
