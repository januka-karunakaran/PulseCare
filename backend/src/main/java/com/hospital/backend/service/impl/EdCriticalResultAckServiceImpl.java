package com.hospital.backend.service.impl;

import com.hospital.backend.model.EdCriticalResultAck;
import com.hospital.backend.repository.EdCriticalResultAckRepository;
import com.hospital.backend.service.EdCriticalResultAckService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class EdCriticalResultAckServiceImpl implements EdCriticalResultAckService {

    private final EdCriticalResultAckRepository repository;

    @Override
    public EdCriticalResultAck acknowledge(String visitId, String resultId, String policyVersion, String escalationReason, String clinicianId) {
        var existing = repository.findByResultId(resultId);
        if (existing.isPresent()) {
            return existing.get();
        }
        return repository.save(EdCriticalResultAck.builder()
                .visitId(visitId)
                .resultId(resultId)
                .policyVersion(policyVersion)
                .escalationReason(escalationReason)
                .acknowledgedBy(clinicianId)
                .acknowledgedAt(Instant.now())
                .build());
    }
}
