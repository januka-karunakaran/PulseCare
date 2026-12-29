package com.hospital.backend.service.supplychain;

import com.hospital.backend.enums.supplychain.SupplyChainMovementType;
import com.hospital.backend.model.supplychain.StockBalance;
import com.hospital.backend.model.supplychain.StockLedgerEntry;
import com.hospital.backend.repository.supplychain.StockLedgerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StockLedgerService {

    private final StockLedgerRepository ledgerRepository;
    private final StockBalanceService balanceService;

    public StockLedgerEntry recordMovement(
            String facilityId,
            String itemId,
            String sku,
            String locationId,
            String batchId,
            SupplyChainMovementType movementType,
            BigDecimal quantity,
            BigDecimal unitCostLkr,
            String referenceType,
            String referenceId,
            String idempotencyKey,
            String actorUserId,
            String actorRole,
            String reasonCode) {
        String tenant = normalizeFacility(facilityId);
        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Movement quantity must be strictly positive");
        }
        if (movementType == null) {
            throw new IllegalArgumentException("Movement type is required");
        }
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existing = ledgerRepository.findByFacilityIdAndIdempotencyKey(tenant, idempotencyKey.trim());
            if (existing.isPresent()) {
                return existing.get();
            }
        }

        BigDecimal onHandDelta = BigDecimal.ZERO;
        BigDecimal reservedDelta = BigDecimal.ZERO;
        BigDecimal quarantinedDelta = BigDecimal.ZERO;

        switch (movementType) {
            case RECEIPT, TRANSFER_IN, ADJUSTMENT_IN, RETURN_IN -> onHandDelta = quantity;
            case ISSUE, TRANSFER_OUT, ADJUSTMENT_OUT, WRITE_OFF -> onHandDelta = quantity.negate();
            case RESERVATION -> reservedDelta = quantity;
            case RESERVATION_RELEASE -> reservedDelta = quantity.negate();
            case QUARANTINE -> quarantinedDelta = quantity;
            case QUARANTINE_RELEASE -> quarantinedDelta = quantity.negate();
        }

        StockBalance updated = balanceService.applyDelta(
                tenant, itemId, locationId, sku, onHandDelta, reservedDelta, quarantinedDelta);

        BigDecimal unitCost = unitCostLkr != null ? unitCostLkr : BigDecimal.ZERO;
        BigDecimal totalCost = unitCost.multiply(quantity);

        StockLedgerEntry entry = StockLedgerEntry.builder()
                .facilityId(tenant)
                .itemId(itemId)
                .sku(sku)
                .locationId(locationId)
                .batchId(batchId)
                .movementType(movementType)
                .quantity(quantity)
                .onHandAfter(updated.getOnHandQuantity())
                .reservedAfter(updated.getReservedQuantity())
                .availableAfter(updated.getAvailableQuantity())
                .unitCostLkr(unitCost)
                .totalCostLkr(totalCost)
                .referenceType(referenceType)
                .referenceId(referenceId)
                .idempotencyKey(idempotencyKey != null && !idempotencyKey.isBlank() ? idempotencyKey.trim() : null)
                .actorUserId(actorUserId)
                .actorRole(actorRole)
                .reasonCode(reasonCode)
                .occurredAt(Instant.now())
                .build();

        return ledgerRepository.save(entry);
    }

    public List<StockLedgerEntry> listByLocation(String facilityId, String locationId) {
        return ledgerRepository.findByFacilityIdAndLocationIdOrderByOccurredAtDesc(normalizeFacility(facilityId), locationId);
    }

    public List<StockLedgerEntry> listByItem(String facilityId, String itemId) {
        return ledgerRepository.findByFacilityIdAndItemIdOrderByOccurredAtDesc(normalizeFacility(facilityId), itemId);
    }

    public List<StockLedgerEntry> listAll(String facilityId) {
        return ledgerRepository.findByFacilityIdOrderByOccurredAtDesc(normalizeFacility(facilityId));
    }

    private String normalizeFacility(String facilityId) {
        return (facilityId == null || facilityId.isBlank()) ? "DEFAULT" : facilityId.trim();
    }
}
