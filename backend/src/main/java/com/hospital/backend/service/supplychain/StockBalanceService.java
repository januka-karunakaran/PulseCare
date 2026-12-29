package com.hospital.backend.service.supplychain;

import com.hospital.backend.enums.supplychain.StockStatus;
import com.hospital.backend.model.supplychain.StockBalance;
import com.hospital.backend.repository.supplychain.StockBalanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StockBalanceService {

    private final StockBalanceRepository balanceRepository;

    public StockBalance getOrInitBalance(String facilityId, String itemId, String locationId, String sku, BigDecimal reorderLevel) {
        String tenant = normalizeFacility(facilityId);
        return balanceRepository.findByFacilityIdAndItemIdAndLocationId(tenant, itemId, locationId)
                .orElseGet(() -> {
                    StockBalance created = StockBalance.builder()
                            .facilityId(tenant)
                            .itemId(itemId)
                            .sku(sku)
                            .locationId(locationId)
                            .onHandQuantity(BigDecimal.ZERO)
                            .reservedQuantity(BigDecimal.ZERO)
                            .quarantinedQuantity(BigDecimal.ZERO)
                            .reorderLevel(reorderLevel != null ? reorderLevel : BigDecimal.ZERO)
                            .updatedAt(Instant.now())
                            .build();
                    created.recalculateDerivedFields();
                    return balanceRepository.save(created);
                });
    }

    public StockBalance applyDelta(
            String facilityId,
            String itemId,
            String locationId,
            String sku,
            BigDecimal onHandDelta,
            BigDecimal reservedDelta,
            BigDecimal quarantinedDelta) {
        StockBalance balance = getOrInitBalance(facilityId, itemId, locationId, sku, BigDecimal.ZERO);

        BigDecimal nextOnHand = balance.getOnHandQuantity().add(onHandDelta != null ? onHandDelta : BigDecimal.ZERO);
        BigDecimal nextReserved = balance.getReservedQuantity().add(reservedDelta != null ? reservedDelta : BigDecimal.ZERO);
        BigDecimal nextQuarantined = balance.getQuarantinedQuantity().add(quarantinedDelta != null ? quarantinedDelta : BigDecimal.ZERO);

        if (!balance.isAllowNegativeStock() && nextOnHand.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException("Negative stock is not permitted for item " + itemId + " at location " + locationId);
        }
        if (nextReserved.compareTo(BigDecimal.ZERO) < 0 || nextQuarantined.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException("Reserved or quarantined quantity cannot be negative");
        }
        if (nextOnHand.subtract(nextReserved).subtract(nextQuarantined).compareTo(BigDecimal.ZERO) < 0
                && !balance.isAllowNegativeStock()) {
            throw new IllegalStateException("Insufficient available stock for item " + itemId + " at location " + locationId);
        }

        balance.setOnHandQuantity(nextOnHand);
        balance.setReservedQuantity(nextReserved);
        balance.setQuarantinedQuantity(nextQuarantined);
        balance.setLastMovementAt(Instant.now());
        balance.setUpdatedAt(Instant.now());
        balance.recalculateDerivedFields();
        return balanceRepository.save(balance);
    }

    public StockBalance updateReorderLevel(String facilityId, String itemId, String locationId, BigDecimal reorderLevel) {
        if (reorderLevel == null || reorderLevel.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Reorder level must be non-negative");
        }
        StockBalance balance = getOrInitBalance(facilityId, itemId, locationId, null, reorderLevel);
        balance.setReorderLevel(reorderLevel);
        balance.setUpdatedAt(Instant.now());
        balance.recalculateDerivedFields();
        return balanceRepository.save(balance);
    }

    public List<StockBalance> listByLocation(String facilityId, String locationId) {
        return balanceRepository.findByFacilityIdAndLocationId(normalizeFacility(facilityId), locationId);
    }

    public List<StockBalance> listByItem(String facilityId, String itemId) {
        return balanceRepository.findByFacilityIdAndItemId(normalizeFacility(facilityId), itemId);
    }

    public List<StockBalance> listLowStock(String facilityId) {
        return balanceRepository.findByFacilityIdAndStockStatus(normalizeFacility(facilityId), StockStatus.LOW_STOCK);
    }

    private String normalizeFacility(String facilityId) {
        return (facilityId == null || facilityId.isBlank()) ? "DEFAULT" : facilityId.trim();
    }
}
