package com.hospital.backend.service.impl;

import com.hospital.backend.model.OrConsumableUsage;
import com.hospital.backend.repository.OrConsumableUsageRepository;
import com.hospital.backend.service.OrConsumableService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class OrConsumableServiceImpl implements OrConsumableService {

    private final OrConsumableUsageRepository repository;

    @Override
    @Transactional
    public OrConsumableUsage recordUsage(String caseId, String itemCode, String batchLot, int quantity, String unit,
                                         BigDecimal unitCost, LocalDate expiryDate, boolean quarantinedOrRecalled,
                                         String idempotencyKey, String actorId) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existing = repository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Consumable quantity must be positive");
        }
        if (quarantinedOrRecalled) {
            throw new IllegalStateException("Cannot consume quarantined or recalled lot: " + batchLot);
        }
        if (expiryDate != null && expiryDate.isBefore(LocalDate.now())) {
            throw new IllegalStateException("Cannot consume expired lot: " + batchLot);
        }
        OrConsumableUsage usage = OrConsumableUsage.builder()
                .caseId(caseId)
                .itemCode(itemCode)
                .batchLotNumber(batchLot)
                .quantity(quantity)
                .unit(unit)
                .unitCostSnapshot(unitCost)
                .expiryDate(expiryDate)
                .quarantinedOrRecalled(false)
                .idempotencyKey(idempotencyKey)
                .recordedBy(actorId)
                .recordedAt(Instant.now())
                .build();
        return repository.save(usage);
    }
}
