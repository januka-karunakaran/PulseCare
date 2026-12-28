package com.hospital.backend.service.interop;

import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.Role;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.User;
import com.hospital.backend.model.interop.PatientExternalIdentifier;
import com.hospital.backend.model.interop.PatientIdentityMergeRequest;
import com.hospital.backend.repository.PatientRepository;
import com.hospital.backend.repository.interop.PatientExternalIdentifierRepository;
import com.hospital.backend.repository.interop.PatientIdentityMergeRequestRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MpiMergeGovernanceService {

    private final PatientIdentityMergeRequestRepository mergeRepository;
    private final PatientRepository patientRepository;
    private final PatientExternalIdentifierRepository identifierRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    public PatientIdentityMergeRequest requestMerge(String survivingPatientId, String sourcePatientId, String reason) {
        if (survivingPatientId.equals(sourcePatientId)) {
            throw new BadRequestException("Cannot merge a patient record with itself");
        }
        if (!patientRepository.existsById(survivingPatientId) || !patientRepository.existsById(sourcePatientId)) {
            throw new ResourceNotFoundException("Both surviving and source patients must exist");
        }
        if (reason == null || reason.isBlank()) {
            throw new BadRequestException("Merge reason is required");
        }
        User actor = authz.getCurrentUser();
        return mergeRepository.save(PatientIdentityMergeRequest.builder()
                .survivingPatientId(survivingPatientId)
                .sourcePatientId(sourcePatientId)
                .reason(reason.trim())
                .status("PENDING_APPROVAL")
                .requestedByUserId(actor.getId())
                .requestedAt(Instant.now())
                .build());
    }

    public PatientIdentityMergeRequest approveMerge(String mergeRequestId) {
        User actor = authz.getCurrentUser();
        if (actor.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Only ADMIN may approve patient identity merges");
        }
        PatientIdentityMergeRequest req = mergeRepository.findById(mergeRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Merge request not found: " + mergeRequestId));
        if (!"PENDING_APPROVAL".equals(req.getStatus())) {
            throw new BadRequestException("Merge request is not PENDING_APPROVAL: " + req.getStatus());
        }
        List<PatientExternalIdentifier> sourceIds = identifierRepository.findByPatientId(req.getSourcePatientId());
        for (PatientExternalIdentifier idRec : sourceIds) {
            idRec.setPatientId(req.getSurvivingPatientId());
            identifierRepository.save(idRec);
        }
        Instant now = Instant.now();
        req.setStatus("APPROVED_MERGED");
        req.setApprovedByUserId(actor.getId());
        req.setApprovedAt(now);
        PatientIdentityMergeRequest saved = mergeRepository.save(req);

        auditService.audit(saved.getSurvivingPatientId(), "PatientIdentityMergeRequest", saved.getId(),
                ClinicalAuditAction.INTEROP_MPI_MERGED, "SUCCESS", null,
                "Merged identifiers from " + saved.getSourcePatientId() + " into " + saved.getSurvivingPatientId());
        return saved;
    }

    public List<PatientIdentityMergeRequest> getPendingMergeRequests() {
        return mergeRepository.findByStatusOrderByRequestedAtDesc("PENDING_APPROVAL");
    }
}
