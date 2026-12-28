package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lis.LisCollectSpecimenRequest;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.LabOrderStatus;
import com.hospital.backend.enums.SpecimenStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.LabOrder;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.LabSpecimenEvent;
import com.hospital.backend.repository.LabOrderRepository;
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
public class LisSpecimenCollectionService {

    private final LabOrderRepository labOrderRepository;
    private final LabSpecimenRepository specimenRepository;
    private final LabSpecimenEventRepository eventRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    public LabSpecimen collectSpecimen(String orderId, LisCollectSpecimenRequest request) {
        LabOrder order = labOrderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Lab order not found: " + orderId));
        if (order.getStatus() == LabOrderStatus.CANCELLED || order.getStatus() == LabOrderStatus.COMPLETED) {
            throw new BadRequestException("Cannot collect specimen for order in status: " + order.getStatus());
        }
        if (request.getExpectedPatientId() != null && !request.getExpectedPatientId().isBlank()
                && !request.getExpectedPatientId().equals(order.getPatientId())) {
            throw new BadRequestException("Patient identity mismatch for lab order " + orderId);
        }
        User actor = authz.getCurrentUser();
        Instant now = Instant.now();
        String specimenNumber = "SPC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        LabSpecimen saved = specimenRepository.save(LabSpecimen.builder()
                .specimenNumber(specimenNumber)
                .labOrderId(order.getId())
                .patientId(order.getPatientId())
                .encounterId(order.getEncounterId())
                .specimenType(request.getSpecimenType().trim())
                .sourceSite(request.getSourceSite())
                .containerType(request.getContainerType())
                .department(request.getDepartment() != null ? request.getDepartment() : order.getPrimaryDepartment())
                .collectionStatus(SpecimenStatus.COLLECTED)
                .collectedAt(now)
                .collectedByUserId(actor.getId())
                .notes(request.getNotes())
                .createdAt(now)
                .updatedAt(now)
                .build());
        eventRepository.save(LabSpecimenEvent.builder()
                .specimenId(saved.getId())
                .labOrderId(order.getId())
                .patientId(order.getPatientId())
                .fromStatus(null)
                .toStatus(SpecimenStatus.COLLECTED)
                .notes("Specimen collected (" + saved.getSpecimenType() + ")")
                .actorUserId(actor.getId())
                .occurredAt(now)
                .build());
        auditService.audit(order.getPatientId(), "LabSpecimen", saved.getId(),
                ClinicalAuditAction.SPECIMEN_COLLECTED, "SUCCESS", null,
                "Collected specimen " + specimenNumber + " for order " + order.getOrderNumber());
        return saved;
    }
}
