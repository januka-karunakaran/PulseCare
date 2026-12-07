package com.hospital.backend.service.impl;

import com.hospital.backend.model.IcuShiftHandoff;
import com.hospital.backend.repository.IcuShiftHandoffRepository;
import com.hospital.backend.service.IcuShiftHandoffService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class IcuShiftHandoffServiceImpl implements IcuShiftHandoffService {

    private final IcuShiftHandoffRepository repository;

    @Override
    public IcuShiftHandoff createHandoff(String encounterId, String sbarSummary, String outgoingId) {
        return repository.save(IcuShiftHandoff.builder()
                .encounterId(encounterId)
                .sbarSummary(sbarSummary)
                .outgoingClinicianId(outgoingId)
                .acknowledged(false)
                .build());
    }

    @Override
    public IcuShiftHandoff acknowledgeHandoff(String handoffId, String incomingId) {
        IcuShiftHandoff h = repository.findById(handoffId)
                .orElseThrow(() -> new IllegalArgumentException("Handoff not found: " + handoffId));
        if (h.isAcknowledged()) {
            return h;
        }
        h.setIncomingClinicianId(incomingId);
        h.setAcknowledged(true);
        h.setAcknowledgedAt(Instant.now());
        return repository.save(h);
    }
}
