package com.hospital.backend.service.impl;

import com.hospital.backend.model.IcuConsumableUsage;
import com.hospital.backend.repository.IcuConsumableUsageRepository;
import com.hospital.backend.service.IcuConsumableService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class IcuConsumableServiceImpl implements IcuConsumableService {

    private final IcuConsumableUsageRepository repository;

    @Override
    @Transactional
    public IcuConsumableUsage recordUsage(String encounterId, String itemCode, String batchLot, int quantity,
                                          LocalDate expiryDate, boolean recalled, String idempotencyKey, String actorId) {
        var existing = repository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return existing.get();
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (recalled || (expiryDate != null && expiryDate.isBefore(LocalDate.now()))) {
            throw new IllegalStateException("Cannot consume recalled or expired lot: " + batchLot);
        }
        return repository.save(IcuConsumableUsage.builder()
                .encounterId(encounterId)
                .itemCode(itemCode)
                .batchLot(batchLot)
                .quantity(quantity)
                .expiryDate(expiryDate)
                .recalled(false)
                .idempotencyKey(idempotencyKey)
                .recordedBy(actorId)
                .recordedAt(Instant.now())
                .build());
    }
}
