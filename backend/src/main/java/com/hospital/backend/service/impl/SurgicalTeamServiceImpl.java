package com.hospital.backend.service.impl;

import com.hospital.backend.dto.or.AssignSurgicalTeamRequest;
import com.hospital.backend.enums.CredentialVerificationStatus;
import com.hospital.backend.model.SurgicalTeamAssignment;
import com.hospital.backend.repository.SurgicalTeamAssignmentRepository;
import com.hospital.backend.service.SurgicalTeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SurgicalTeamServiceImpl implements SurgicalTeamService {

    private final SurgicalTeamAssignmentRepository assignmentRepository;

    @Override
    public SurgicalTeamAssignment assignMember(AssignSurgicalTeamRequest request, String actorId) {
        if (!request.getStartAt().isBefore(request.getEndAt())) {
            throw new IllegalArgumentException("startAt must be before endAt");
        }
        List<SurgicalTeamAssignment> overlaps = assignmentRepository
                .findByStaffIdAndActiveTrueAndStartAtLessThanAndEndAtGreaterThan(
                        request.getStaffId(), request.getEndAt(), request.getStartAt());
        if (!overlaps.isEmpty()) {
            throw new IllegalStateException("Staff member has an overlapping surgical assignment");
        }
        SurgicalTeamAssignment assignment = SurgicalTeamAssignment.builder()
                .caseId(request.getCaseId())
                .staffId(request.getStaffId())
                .role(request.getRole())
                .credentialStatus(CredentialVerificationStatus.NOT_VERIFIED)
                .startAt(request.getStartAt())
                .endAt(request.getEndAt())
                .active(true)
                .assignedBy(actorId)
                .assignedAt(Instant.now())
                .build();
        return assignmentRepository.save(assignment);
    }

    @Override
    public SurgicalTeamAssignment verifyCredential(String assignmentId, String verifierId) {
        SurgicalTeamAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found: " + assignmentId));
        if (assignment.getStaffId().equals(verifierId)) {
            throw new IllegalStateException("Self-verification of surgical credentials is not permitted");
        }
        assignment.setCredentialStatus(CredentialVerificationStatus.VERIFIED_BY_ADMIN);
        assignment.setVerifiedBy(verifierId);
        assignment.setVerifiedAt(Instant.now());
        return assignmentRepository.save(assignment);
    }

    @Override
    public List<SurgicalTeamAssignment> listCaseTeam(String caseId) {
        return assignmentRepository.findByCaseIdAndActiveTrue(caseId);
    }
}
