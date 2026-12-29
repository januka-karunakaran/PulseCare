package com.hospital.backend.service.supplychain;

import com.hospital.backend.enums.supplychain.SupplyChainBatchStatus;
import com.hospital.backend.model.supplychain.InventoryValuationSnapshot;
import com.hospital.backend.model.supplychain.SupplyChainBatch;
import com.hospital.backend.repository.supplychain.InventoryValuationSnapshotRepository;
import com.hospital.backend.repository.supplychain.SupplyChainBatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryValuationService {

    private final InventoryValuationSnapshotRepository snapshotRepository;
    private final SupplyChainBatchRepository batchRepository;

    public InventoryValuationSnapshot captureLocationValuationSnapshot(
            String facilityId, String locationId, String actorUserId) {
        String tenant = normalizeFacility(facilityId);
        List<SupplyChainBatch> batches = batchRepository.findAll().stream()
                .filter(b -> tenant.equals(b.getFacilityId()))
                .filter(b -> locationId == null || locationId.isBlank() || locationId.equals(b.getLocationId()))
                .filter(b -> b.getStatus() == SupplyChainBatchStatus.ACTIVE)
                .filter(b -> b.getRemainingQuantity() != null && b.getRemainingQuantity().compareTo(BigDecimal.ZERO) > 0)
                .toList();

        BigDecimal totalVal = BigDecimal.ZERO;
        BigDecimal totalQty = BigDecimal.ZERO;
        List<InventoryValuationSnapshot.ValuationLine> lines = new ArrayList<>();

        for (SupplyChainBatch b : batches) {
            BigDecimal unitCost = b.getUnitCostLkr() != null ? b.getUnitCostLkr() : BigDecimal.ZERO;
            BigDecimal lineVal = unitCost.multiply(b.getRemainingQuantity()).setScale(2, RoundingMode.HALF_UP);
            lines.add(InventoryValuationSnapshot.ValuationLine.builder()
                    .itemId(b.getItemId())
                    .sku(b.getSku())
                    .batchNumber(b.getBatchNumber())
                    .quantity(b.getRemainingQuantity())
                    .unitCostLkr(unitCost)
                    .lineValueLkr(lineVal)
                    .build());
            totalVal = totalVal.add(lineVal);
            totalQty = totalQty.add(b.getRemainingQuantity());
        }

        return snapshotRepository.save(InventoryValuationSnapshot.builder()
                .facilityId(tenant)
                .locationId(locationId != null && !locationId.isBlank() ? locationId : "ALL_LOCATIONS")
                .valuationMethod("BATCH_ACQUISITION_COST")
                .totalValuationLkr(totalVal)
                .totalUnits(totalQty)
                .lines(lines)
                .capturedByUserId(actorUserId)
                .capturedAt(Instant.now())
                .build());
    }

    public List<InventoryValuationSnapshot> listHistory(String facilityId, String locationId) {
        String tenant = normalizeFacility(facilityId);
        return (locationId != null && !locationId.isBlank())
                ? snapshotRepository.findByFacilityIdAndLocationIdOrderByCapturedAtDesc(tenant, locationId)
                : snapshotRepository.findByFacilityIdOrderByCapturedAtDesc(tenant);
    }

    private String normalizeFacility(String facilityId) {
        return (facilityId == null || facilityId.isBlank()) ? "DEFAULT" : facilityId.trim();
    }
}
