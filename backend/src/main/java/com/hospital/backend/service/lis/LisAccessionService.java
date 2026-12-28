package com.hospital.backend.service.lis;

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
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LisAccessionService {

    private final LabSpecimenRepository specimenRepository;
    private final LabSpecimenEventRepository eventRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    public LabSpecimen accessionSpecimen(String specimenId, String requestedAccessionNumber) {
        LabSpecimen specimen = specimenRepository.findById(specimenId)
                .orElseThrow(() -> new ResourceNotFoundException("Specimen not found: " + specimenId));
        if (specimen.getCollectionStatus() != SpecimenStatus.COLLECTED
                && specimen.getCollectionStatus() != SpecimenStatus.RECEIVED) {
            throw new BadRequestException("Specimen cannot be accessioned from status: " + specimen.getCollectionStatus());
        }
        String accessionNumber = (requestedAccessionNumber != null && !requestedAccessionNumber.isBlank())
                ? requestedAccessionNumber.trim().toUpperCase()
                : "ACC-" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
        if (specimenRepository.existsByAccessionNumber(accessionNumber)) {
            throw new BadRequestException("Accession number already in use: " + accessionNumber);
        }
        User actor = authz.getCurrentUser();
        Instant now = Instant.now();
        SpecimenStatus previous = specimen.getCollectionStatus();
        if (specimen.getReceivedAt() == null) {
            specimen.setReceivedAt(now);
            specimen.setReceivedByUserId(actor.getId());
        }
        specimen.setAccessionNumber(accessionNumber);
        specimen.setAccessionedAt(now);
        specimen.setAccessionedByUserId(actor.getId());
        specimen.setCollectionStatus(SpecimenStatus.ACCESSIONED);
        specimen.setUpdatedAt(now);
        LabSpecimen saved = specimenRepository.save(specimen);

        eventRepository.save(LabSpecimenEvent.builder()
                .specimenId(saved.getId())
                .labOrderId(saved.getLabOrderId())
                .patientId(saved.getPatientId())
                .fromStatus(previous)
                .toStatus(SpecimenStatus.ACCESSIONED)
                .notes("Accessioned with number " + accessionNumber)
                .actorUserId(actor.getId())
                .occurredAt(now)
                .build());
        auditService.audit(saved.getPatientId(), "LabSpecimen", saved.getId(),
                ClinicalAuditAction.LIS_SPECIMEN_ACCESSIONED, "SUCCESS", null,
                "Accessioned specimen " + saved.getSpecimenNumber() + " as " + accessionNumber);
        return saved;
    }
}
