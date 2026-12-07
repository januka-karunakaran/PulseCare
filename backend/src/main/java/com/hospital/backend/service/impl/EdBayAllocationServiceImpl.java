package com.hospital.backend.service.impl;

import com.hospital.backend.model.EdBayAllocation;
import com.hospital.backend.repository.EdBayAllocationRepository;
import com.hospital.backend.service.EdBayAllocationService;
import com.hospital.backend.service.EdBayService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class EdBayAllocationServiceImpl implements EdBayAllocationService {

    private final EdBayAllocationRepository repository;
    private final EdBayService edBayService;

    @Override
    @Transactional
    public EdBayAllocation allocateBay(String bayId, String visitId, String idempotencyKey, String actorId) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existing = repository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        if (!edBayService.isBayAvailable(bayId)) {
            throw new IllegalStateException("ED bay is not available: " + bayId);
        }
        if (repository.existsByBayIdAndActiveTrue(bayId)) {
            throw new IllegalStateException("ED bay is already occupied: " + bayId);
        }
        EdBayAllocation alloc = EdBayAllocation.builder()
                .bayId(bayId)
                .visitId(visitId)
                .active(true)
                .idempotencyKey(idempotencyKey)
                .allocatedBy(actorId)
                .allocatedAt(Instant.now())
                .build();
        return repository.save(alloc);
    }

    @Override
    @Transactional
    public EdBayAllocation releaseBay(String allocationId) {
        EdBayAllocation alloc = repository.findById(allocationId)
                .orElseThrow(() -> new IllegalArgumentException("Allocation not found: " + allocationId));
        alloc.setActive(false);
        alloc.setReleasedAt(Instant.now());
        return repository.save(alloc);
    }
}
