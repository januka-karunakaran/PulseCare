package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lis.LisRejectSpecimenRequest;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.SpecimenStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.LabSpecimenEvent;
import com.hospital.backend.repository.LabSpecimenRepository;
import com.hospital.backend.repository.lis.LabSpecimenEventRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class LisSpecimenRejectionService {

    private final LabSpecimenRepository specimenRepository;
    private final LabSpecimenEventRepository eventRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    public LabSpecimen rejectSpecimen(String specimenId, LisRejectSpecimenRequest request) {
        LabSpecimen specimen = specimenRepository.findById(specimenId)
                .orElseThrow(() -> new ResourceNotFoundException("Specimen not found: " + specimenId));
        if (specimen.getCollectionStatus() == SpecimenStatus.COMPLETED
                || specimen.getCollectionStatus() == SpecimenStatus.REJECTED
                || specimen.getCollectionStatus() == SpecimenStatus.RECOLLECTED) {
            throw new BadRequestException("Cannot reject specimen in status: " + specimen.getCollectionStatus());
        }
        User actor = authz.getCurrentUser();
        Instant now = Instant.now();
        SpecimenStatus previous = specimen.getCollectionStatus();
        specimen.setCollectionStatus(SpecimenStatus.REJECTED);
        specimen.setRejectedAt(now);
        specimen.setRejectedByUserId(actor.getId());
        specimen.setRejectionCategory(request.getRejectionCategory());
        specimen.setRejectionReason(request.getRejectionReason().trim());
        specimen.setUpdatedAt(now);
        LabSpecimen saved = specimenRepository.save(specimen);

        eventRepository.save(LabSpecimenEvent.builder()
                .specimenId(saved.getId())
                .labOrderId(saved.getLabOrderId())
                .patientId(saved.getPatientId())
                .fromStatus(previous)
                .toStatus(SpecimenStatus.REJECTED)
                .notes("Rejected [" + request.getRejectionCategory() + "]: " + request.getRejectionReason().trim())
                .actorUserId(actor.getId())
                .occurredAt(now)
                .build());
        auditService.audit(saved.getPatientId(), "LabSpecimen", saved.getId(),
                ClinicalAuditAction.SPECIMEN_REJECTED, "SUCCESS", null,
                request.getRejectionCategory() + ": " + request.getRejectionReason().trim());
        return saved;
    }
}
