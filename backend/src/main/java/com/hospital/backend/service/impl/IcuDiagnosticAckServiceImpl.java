package com.hospital.backend.service.impl;

import com.hospital.backend.model.IcuDiagnosticAck;
import com.hospital.backend.repository.IcuDiagnosticAckRepository;
import com.hospital.backend.service.IcuDiagnosticAckService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class IcuDiagnosticAckServiceImpl implements IcuDiagnosticAckService {

    private final IcuDiagnosticAckRepository repository;

    @Override
    public IcuDiagnosticAck acknowledgeResult(String encounterId, String labResultId, String clinicianId) {
        var existing = repository.findByLabResultId(labResultId);
        if (existing.isPresent()) {
            return existing.get();
        }
        return repository.save(IcuDiagnosticAck.builder()
                .encounterId(encounterId)
                .labResultId(labResultId)
                .acknowledgedBy(clinicianId)
                .acknowledgedAt(Instant.now())
                .build());
    }
}
