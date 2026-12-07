package com.hospital.backend.service.impl;

import com.hospital.backend.model.IcuBedAllocation;
import com.hospital.backend.repository.IcuBedAllocationRepository;
import com.hospital.backend.service.IcuBedService;
import com.hospital.backend.service.IcuOccupancyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class IcuOccupancyServiceImpl implements IcuOccupancyService {

    private final IcuBedAllocationRepository repository;
    private final IcuBedService icuBedService;

    @Override
    @Transactional
    public IcuBedAllocation allocateBed(String bedId, String patientId, String encounterId, String idempotencyKey, String actorId) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existing = repository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        if (!icuBedService.isBedAvailable(bedId)) {
            throw new IllegalStateException("ICU bed is not available: " + bedId);
        }
        if (repository.existsByBedIdAndActiveTrue(bedId)) {
            throw new IllegalStateException("ICU bed is already occupied: " + bedId);
        }
        return repository.save(IcuBedAllocation.builder()
                .bedId(bedId)
                .patientId(patientId)
                .encounterId(encounterId)
                .active(true)
                .idempotencyKey(idempotencyKey)
                .allocatedBy(actorId)
                .allocatedAt(Instant.now())
                .build());
    }

    @Override
    @Transactional
    public IcuBedAllocation releaseBed(String allocationId) {
        IcuBedAllocation alloc = repository.findById(allocationId)
                .orElseThrow(() -> new IllegalArgumentException("ICU allocation not found: " + allocationId));
        alloc.setActive(false);
        alloc.setReleasedAt(Instant.now());
        return repository.save(alloc);
    }
}
