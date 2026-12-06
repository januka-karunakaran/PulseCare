package com.hospital.backend.service.impl;

import com.hospital.backend.model.PacuHandoff;
import com.hospital.backend.repository.PacuHandoffRepository;
import com.hospital.backend.service.PacuHandoffService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class PacuHandoffServiceImpl implements PacuHandoffService {

    private final PacuHandoffRepository repository;

    @Override
    public PacuHandoff initiateHandoff(String caseId, String patientId, String sbarSummary, String sendingClinicianId) {
        PacuHandoff handoff = repository.findByCaseId(caseId)
                .orElseGet(() -> PacuHandoff.builder()
                        .caseId(caseId)
                        .patientId(patientId)
                        .sendingClinicianId(sendingClinicianId)
                        .sbarSummary(sbarSummary)
                        .acknowledged(false)
                        .sentAt(Instant.now())
                        .build());
        return repository.save(handoff);
    }

    @Override
    public PacuHandoff acknowledgeHandoff(String caseId, String receivingClinicianId) {
        PacuHandoff handoff = repository.findByCaseId(caseId)
                .orElseThrow(() -> new IllegalArgumentException("PACU handoff not found for case: " + caseId));
        if (handoff.isAcknowledged()) {
            return handoff;
        }
        handoff.setReceivingPacuClinicianId(receivingClinicianId);
        handoff.setAcknowledged(true);
        handoff.setAcknowledgedAt(Instant.now());
        return repository.save(handoff);
    }
}
