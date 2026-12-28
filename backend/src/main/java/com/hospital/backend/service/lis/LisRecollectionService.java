package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lis.LisCollectSpecimenRequest;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.SpecimenStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.LabSpecimenEvent;
import com.hospital.backend.model.lis.SpecimenRecollectionRequest;
import com.hospital.backend.repository.LabSpecimenRepository;
import com.hospital.backend.repository.lis.LabSpecimenEventRepository;
import com.hospital.backend.repository.lis.SpecimenRecollectionRequestRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LisRecollectionService {

    private final LabSpecimenRepository specimenRepository;
    private final SpecimenRecollectionRequestRepository recollectionRepository;
    private final LabSpecimenEventRepository eventRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    public SpecimenRecollectionRequest requestRecollection(String rejectedSpecimenId, String notes) {
        LabSpecimen original = specimenRepository.findById(rejectedSpecimenId)
                .orElseThrow(() -> new ResourceNotFoundException("Specimen not found: " + rejectedSpecimenId));
        if (original.getCollectionStatus() != SpecimenStatus.REJECTED) {
            throw new BadRequestException("Recollection can only be requested for a REJECTED specimen");
        }
        if (original.getReplacementSpecimenId() != null) {
            throw new BadRequestException("Specimen already has a replacement specimen");
        }
        User actor = authz.getCurrentUser();
        Instant now = Instant.now();
        SpecimenRecollectionRequest saved = recollectionRepository.save(SpecimenRecollectionRequest.builder()
                .originalSpecimenId(original.getId())
                .labOrderId(original.getLabOrderId())
                .patientId(original.getPatientId())
                .status("PENDING")
                .reason(notes != null && !notes.isBlank() ? notes.trim() : original.getRejectionReason())
                .requestedByUserId(actor.getId())
                .requestedAt(now)
                .build());
        auditService.audit(original.getPatientId(), "SpecimenRecollectionRequest", saved.getId(),
                ClinicalAuditAction.LIS_RECOLLECTION_REQUESTED, "SUCCESS", null,
                "Requested recollection for rejected specimen " + original.getSpecimenNumber());
        return saved;
    }

    public LabSpecimen completeRecollection(String requestId, LisCollectSpecimenRequest request) {
        SpecimenRecollectionRequest req = recollectionRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Recollection request not found: " + requestId));
        if (!"PENDING".equals(req.getStatus())) {
            throw new BadRequestException("Recollection request is not PENDING: " + req.getStatus());
        }
        LabSpecimen original = specimenRepository.findById(req.getOriginalSpecimenId())
                .orElseThrow(() -> new ResourceNotFoundException("Original specimen not found: " + req.getOriginalSpecimenId()));
        if (request.getExpectedPatientId() != null && !request.getExpectedPatientId().isBlank()
                && !request.getExpectedPatientId().equals(original.getPatientId())) {
            throw new BadRequestException("Patient mismatch on recollection");
        }
        User actor = authz.getCurrentUser();
        Instant now = Instant.now();
        String specimenNumber = "SPC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        LabSpecimen replacement = specimenRepository.save(LabSpecimen.builder()
                .specimenNumber(specimenNumber)
                .labOrderId(original.getLabOrderId())
                .patientId(original.getPatientId())
                .encounterId(original.getEncounterId())
                .specimenType(request.getSpecimenType().trim())
                .sourceSite(request.getSourceSite())
                .containerType(request.getContainerType())
                .department(request.getDepartment() != null ? request.getDepartment() : original.getDepartment())
                .collectionStatus(SpecimenStatus.COLLECTED)
                .collectedAt(now)
                .collectedByUserId(actor.getId())
                .replacedSpecimenId(original.getId())
                .notes(request.getNotes())
                .createdAt(now)
                .updatedAt(now)
                .build());

        original.setReplacementSpecimenId(replacement.getId());
        original.setUpdatedAt(now);
        specimenRepository.save(original);

        req.setReplacementSpecimenId(replacement.getId());
        req.setStatus("COMPLETED");
        req.setCompletedByUserId(actor.getId());
        req.setCompletedAt(now);
        recollectionRepository.save(req);

        eventRepository.save(LabSpecimenEvent.builder()
                .specimenId(replacement.getId())
                .labOrderId(replacement.getLabOrderId())
                .patientId(replacement.getPatientId())
                .fromStatus(null)
                .toStatus(SpecimenStatus.COLLECTED)
                .notes("Recollection replacement for rejected specimen " + original.getSpecimenNumber())
                .actorUserId(actor.getId())
                .occurredAt(now)
                .build());
        return replacement;
    }
}
