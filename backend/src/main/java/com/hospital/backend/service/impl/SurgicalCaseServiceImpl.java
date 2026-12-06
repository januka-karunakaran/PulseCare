package com.hospital.backend.service.impl;

import com.hospital.backend.dto.or.CreateSurgicalCaseRequest;
import com.hospital.backend.enums.SurgicalCaseStatus;
import com.hospital.backend.model.SurgicalCase;
import com.hospital.backend.repository.SurgicalCaseRepository;
import com.hospital.backend.service.SurgicalCaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SurgicalCaseServiceImpl implements SurgicalCaseService {

    private final SurgicalCaseRepository surgicalCaseRepository;

    private static final Map<SurgicalCaseStatus, Set<SurgicalCaseStatus>> ALLOWED_TRANSITIONS = Map.of(
            SurgicalCaseStatus.DRAFT, EnumSet.of(SurgicalCaseStatus.REQUESTED, SurgicalCaseStatus.CANCELLED),
            SurgicalCaseStatus.REQUESTED, EnumSet.of(SurgicalCaseStatus.APPROVED, SurgicalCaseStatus.CANCELLED),
            SurgicalCaseStatus.APPROVED, EnumSet.of(SurgicalCaseStatus.SCHEDULED, SurgicalCaseStatus.CANCELLED),
            SurgicalCaseStatus.SCHEDULED, EnumSet.of(SurgicalCaseStatus.IN_PROGRESS, SurgicalCaseStatus.CANCELLED),
            SurgicalCaseStatus.IN_PROGRESS, EnumSet.of(SurgicalCaseStatus.COMPLETED, SurgicalCaseStatus.CANCELLED),
            SurgicalCaseStatus.COMPLETED, EnumSet.noneOf(SurgicalCaseStatus.class),
            SurgicalCaseStatus.CANCELLED, EnumSet.noneOf(SurgicalCaseStatus.class)
    );

    @Override
    public SurgicalCase createCase(CreateSurgicalCaseRequest request, String requestorId) {
        if (request.getIdempotencyKey() != null && !request.getIdempotencyKey().isBlank()) {
            var existing = surgicalCaseRepository.findByIdempotencyKey(request.getIdempotencyKey());
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        SurgicalCase sc = SurgicalCase.builder()
                .caseNumber("SC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .idempotencyKey(request.getIdempotencyKey())
                .patientId(request.getPatientId())
                .encounterId(request.getEncounterId())
                .procedureCode(request.getProcedureCode())
                .procedureName(request.getProcedureName())
                .urgency(request.getUrgency())
                .siteOrLaterality(request.getSiteOrLaterality())
                .requestorId(requestorId)
                .primarySurgeonId(request.getPrimarySurgeonId())
                .plannedStartAt(request.getPlannedStartAt())
                .plannedEndAt(request.getPlannedEndAt())
                .status(SurgicalCaseStatus.REQUESTED)
                .build();
        return surgicalCaseRepository.save(sc);
    }

    @Override
    public SurgicalCase transitionStatus(String caseId, SurgicalCaseStatus targetStatus, String reason, String actorId) {
        SurgicalCase sc = surgicalCaseRepository.findById(caseId)
                .orElseThrow(() -> new IllegalArgumentException("Surgical case not found: " + caseId));
        Set<SurgicalCaseStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(sc.getStatus(), EnumSet.noneOf(SurgicalCaseStatus.class));
        if (!allowed.contains(targetStatus)) {
            throw new IllegalStateException("Forbidden transition from " + sc.getStatus() + " to " + targetStatus);
        }
        sc.setStatus(targetStatus);
        if (targetStatus == SurgicalCaseStatus.CANCELLED) {
            sc.setCancellationReason(reason);
        }
        return surgicalCaseRepository.save(sc);
    }

    @Override
    public SurgicalCase getCaseForActor(String caseId, String actorId, boolean isStaffOrAdmin) {
        SurgicalCase sc = surgicalCaseRepository.findById(caseId)
                .orElseThrow(() -> new IllegalArgumentException("Surgical case not found: " + caseId));
        if (!isStaffOrAdmin && !sc.getPatientId().equals(actorId)) {
            throw new AccessDeniedException("Access denied to surgical case");
        }
        return sc;
    }

    @Override
    public Page<SurgicalCase> listByPatient(String patientId, Pageable pageable) {
        return surgicalCaseRepository.findByPatientId(patientId, pageable);
    }
}
