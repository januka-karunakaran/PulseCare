package com.hospital.backend.service.lis;

import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.LabSpecimenEvent;
import com.hospital.backend.repository.LabSpecimenRepository;
import com.hospital.backend.repository.lis.LabSpecimenEventRepository;
import com.hospital.backend.security.AuthorizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LisBarcodeService {

    private final LabSpecimenRepository specimenRepository;
    private final LabSpecimenEventRepository eventRepository;
    private final AuthorizationService authz;

    public LabSpecimen assignOrGenerateBarcode(String specimenId, String requestedBarcode) {
        LabSpecimen specimen = specimenRepository.findById(specimenId)
                .orElseThrow(() -> new ResourceNotFoundException("Specimen not found: " + specimenId));
        String barcode = (requestedBarcode != null && !requestedBarcode.isBlank())
                ? requestedBarcode.trim().toUpperCase()
                : "BC-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        if (specimenRepository.existsByBarcodeValue(barcode)) {
            throw new BadRequestException("Barcode already assigned to another specimen: " + barcode);
        }
        User actor = authz.getCurrentUser();
        Instant now = Instant.now();
        specimen.setBarcodeValue(barcode);
        specimen.setUpdatedAt(now);
        LabSpecimen saved = specimenRepository.save(specimen);
        eventRepository.save(LabSpecimenEvent.builder()
                .specimenId(saved.getId())
                .labOrderId(saved.getLabOrderId())
                .patientId(saved.getPatientId())
                .fromStatus(saved.getCollectionStatus())
                .toStatus(saved.getCollectionStatus())
                .notes("Barcode assigned: " + barcode)
                .actorUserId(actor.getId())
                .occurredAt(now)
                .build());
        return saved;
    }

    public LabSpecimen lookupByBarcode(String barcodeValue, String expectedPatientId) {
        if (barcodeValue == null || barcodeValue.isBlank()) {
            throw new BadRequestException("Barcode value is required");
        }
        LabSpecimen specimen = specimenRepository.findByBarcodeValue(barcodeValue.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Specimen not found for barcode: " + barcodeValue));
        if (!authz.canAccessPatient(specimen.getPatientId())) {
            throw new AccessDeniedException("Access denied to specimen barcode");
        }
        if (expectedPatientId != null && !expectedPatientId.isBlank()
                && !expectedPatientId.equals(specimen.getPatientId())) {
            throw new BadRequestException("Scanned barcode belongs to a different patient");
        }
        return specimen;
    }
}
