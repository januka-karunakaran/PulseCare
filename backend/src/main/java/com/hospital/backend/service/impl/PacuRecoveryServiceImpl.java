package com.hospital.backend.service.impl;

import com.hospital.backend.model.PacuRecoveryRecord;
import com.hospital.backend.repository.PacuRecoveryRepository;
import com.hospital.backend.service.PacuRecoveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class PacuRecoveryServiceImpl implements PacuRecoveryService {

    private final PacuRecoveryRepository repository;

    @Override
    public PacuRecoveryRecord admitToPacu(String caseId, String patientId, String pacuBedId, boolean outpatient) {
        if (repository.existsByPacuBedIdAndActiveInPacuTrue(pacuBedId)) {
            throw new IllegalStateException("PACU bed is already occupied: " + pacuBedId);
        }
        PacuRecoveryRecord rec = PacuRecoveryRecord.builder()
                .caseId(caseId)
                .patientId(patientId)
                .pacuBedId(pacuBedId)
                .activeInPacu(true)
                .outpatient(outpatient)
                .clearedForTransfer(false)
                .build();
        return repository.save(rec);
    }

    @Override
    public PacuRecoveryRecord signClinicalClearance(String caseId, String destinationBedId, String clinicianId) {
        PacuRecoveryRecord rec = repository.findByCaseId(caseId)
                .orElseThrow(() -> new IllegalArgumentException("PACU record not found for case: " + caseId));
        if (!rec.isOutpatient() && (destinationBedId == null || destinationBedId.isBlank())) {
            throw new IllegalArgumentException("Inpatient transfer requires a destination bed ID");
        }
        rec.setClearedForTransfer(true);
        rec.setActiveInPacu(false);
        rec.setClinicalClearanceSignedBy(clinicianId);
        rec.setClearedAt(Instant.now());
        rec.setDestinationBedId(rec.isOutpatient() ? null : destinationBedId);
        return repository.save(rec);
    }
}
