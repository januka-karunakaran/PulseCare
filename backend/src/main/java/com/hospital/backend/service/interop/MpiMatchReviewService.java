package com.hospital.backend.service.interop;

import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.interop.MpiMatchStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.User;
import com.hospital.backend.model.interop.MpiMatchCandidate;
import com.hospital.backend.repository.interop.MpiMatchCandidateRepository;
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
public class MpiMatchReviewService {

    private static final Set<Role> REVIEWER_ROLES = EnumSet.of(Role.ADMIN, Role.DOCTOR);

    private final MpiMatchCandidateRepository candidateRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    public MpiMatchCandidate reviewCandidate(String candidateId, boolean confirmMatch, String reason) {
        User actor = authz.getCurrentUser();
        if (!REVIEWER_ROLES.contains(actor.getRole())) {
            throw new AccessDeniedException("Only ADMIN or DOCTOR may review MPI match candidates");
        }
        if (reason == null || reason.isBlank()) {
            throw new BadRequestException("Review reason is required");
        }
        MpiMatchCandidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new ResourceNotFoundException("MPI candidate not found: " + candidateId));
        candidate.setStatus(confirmMatch ? MpiMatchStatus.CONFIRMED_MATCH : MpiMatchStatus.REJECTED_MATCH);
        candidate.setReviewedByUserId(actor.getId());
        candidate.setReviewNotes(reason.trim());
        candidate.setReviewedAt(Instant.now());
        MpiMatchCandidate saved = candidateRepository.save(candidate);

        auditService.audit(saved.getCandidatePatientId(), "MpiMatchCandidate", saved.getId(),
                ClinicalAuditAction.INTEROP_MPI_REVIEWED, "SUCCESS", null,
                (confirmMatch ? "CONFIRMED_MATCH" : "REJECTED_MATCH") + ": " + reason.trim());
        return saved;
    }

    public List<MpiMatchCandidate> getPendingCandidates() {
        return candidateRepository.findByStatusOrderByCreatedAtDesc(MpiMatchStatus.CANDIDATE);
    }
}
