package com.hospital.backend.service.impl;

import com.hospital.backend.model.IcuInfusionRecord;
import com.hospital.backend.repository.IcuInfusionRepository;
import com.hospital.backend.service.IcuInfusionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class IcuInfusionServiceImpl implements IcuInfusionService {

    private final IcuInfusionRepository repository;

    @Override
    @Transactional
    public IcuInfusionRecord recordInfusion(String encounterId, String orderId, String status, String idempotencyKey, String actorId) {
        var existing = repository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return existing.get();
        }
        return repository.save(IcuInfusionRecord.builder()
                .encounterId(encounterId)
                .orderId(orderId)
                .status(status)
                .idempotencyKey(idempotencyKey)
                .documentedBy(actorId)
                .occurredAt(Instant.now())
                .build());
    }
}
