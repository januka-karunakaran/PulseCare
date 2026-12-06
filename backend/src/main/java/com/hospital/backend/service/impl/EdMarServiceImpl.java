package com.hospital.backend.service.impl;

import com.hospital.backend.model.EdMarRecord;
import com.hospital.backend.repository.EdMarRepository;
import com.hospital.backend.service.EdMarService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class EdMarServiceImpl implements EdMarService {

    private final EdMarRepository repository;

    @Override
    @Transactional
    public EdMarRecord recordAdministration(String visitId, String orderId, String patientId, String outcome, String idempotencyKey, String actorId) {
        var existing = repository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return existing.get();
        }
        return repository.save(EdMarRecord.builder()
                .visitId(visitId)
                .orderId(orderId)
                .patientId(patientId)
                .outcome(outcome)
                .idempotencyKey(idempotencyKey)
                .administeredBy(actorId)
                .administeredAt(Instant.now())
                .build());
    }
}
