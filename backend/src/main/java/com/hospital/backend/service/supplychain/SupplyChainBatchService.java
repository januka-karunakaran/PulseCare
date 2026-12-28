package com.hospital.backend.service.supplychain;

import com.hospital.backend.enums.supplychain.SupplyChainBatchStatus;
import com.hospital.backend.model.supplychain.SupplyChainBatch;
import com.hospital.backend.repository.supplychain.SupplyChainBatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SupplyChainBatchService {

    private final SupplyChainBatchRepository batchRepository;

    public SupplyChainBatch registerBatch(String facilityId, SupplyChainBatch req) {
        String tenant = normalizeFacility(facilityId);
        if (req.getBatchNumber() == null || req.getBatchNumber().isBlank()) {
            throw new IllegalArgumentException("Batch number is required");
        }
        if (req.getReceivedQuantity() == null || req.getReceivedQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Received quantity must be strictly positive");
        }
        if (req.getExpiryDate() != null && req.getManufacturingDate() != null
                && req.getExpiryDate().isBefore(req.getManufacturingDate())) {
            throw new IllegalArgumentException("Expiry date cannot precede manufacturing date");
        }
        String batchNum = req.getBatchNumber().trim();
        var existing = batchRepository.findByFacilityIdAndItemIdAndLocationIdAndBatchNumber(
                tenant, req.getItemId(), req.getLocationId(), batchNum);
        if (existing.isPresent()) {
            SupplyChainBatch b = existing.get();
            b.setReceivedQuantity(b.getReceivedQuantity().add(req.getReceivedQuantity()));
            b.setRemainingQuantity(b.getRemainingQuantity().add(req.getReceivedQuantity()));
            if (b.getStatus() == SupplyChainBatchStatus.DEPLETED) {
                b.setStatus(SupplyChainBatchStatus.ACTIVE);
            }
            return batchRepository.save(b);
        }

        SupplyChainBatchStatus initialStatus = (req.getExpiryDate() != null && !req.getExpiryDate().isAfter(LocalDate.now()))
                ? SupplyChainBatchStatus.EXPIRED
                : SupplyChainBatchStatus.ACTIVE;

        return batchRepository.save(SupplyChainBatch.builder()
                .facilityId(tenant)
                .itemId(req.getItemId())
                .sku(req.getSku())
                .locationId(req.getLocationId())
                .batchNumber(batchNum)
                .supplierId(req.getSupplierId())
                .supplierReference(req.getSupplierReference())
                .manufacturingDate(req.getManufacturingDate())
                .expiryDate(req.getExpiryDate())
                .receivedQuantity(req.getReceivedQuantity())
                .remainingQuantity(req.getReceivedQuantity())
                .unitCostLkr(req.getUnitCostLkr() != null ? req.getUnitCostLkr() : BigDecimal.ZERO)
                .status(initialStatus)
                .receivedAt(Instant.now())
                .build());
    }

    public SupplyChainBatch consumeFromBatch(String facilityId, String batchId, BigDecimal quantity) {
        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Quantity must be strictly positive");
        }
        String tenant = normalizeFacility(facilityId);
        SupplyChainBatch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new IllegalArgumentException("Batch not found: " + batchId));
        if (!tenant.equals(batch.getFacilityId())) {
            throw new IllegalStateException("Cross-facility batch access denied");
        }
        if (batch.getStatus() != SupplyChainBatchStatus.ACTIVE) {
            throw new IllegalStateException("Cannot consume from batch with status " + batch.getStatus());
        }
        if (batch.getExpiryDate() != null && !batch.getExpiryDate().isAfter(LocalDate.now())) {
            batch.setStatus(SupplyChainBatchStatus.EXPIRED);
            batchRepository.save(batch);
            throw new IllegalStateException("Cannot issue expired batch: " + batch.getBatchNumber());
        }
        if (batch.getRemainingQuantity().compareTo(quantity) < 0) {
            throw new IllegalStateException("Insufficient remaining batch quantity");
        }
        batch.setRemainingQuantity(batch.getRemainingQuantity().subtract(quantity));
        if (batch.getRemainingQuantity().compareTo(BigDecimal.ZERO) == 0) {
            batch.setStatus(SupplyChainBatchStatus.DEPLETED);
        }
        return batchRepository.save(batch);
    }

    public List<SupplyChainBatch> listByItemAndLocation(String facilityId, String itemId, String locationId) {
        return batchRepository.findByFacilityIdAndItemIdAndLocationIdOrderByExpiryDateAsc(
                normalizeFacility(facilityId), itemId, locationId);
    }

    public List<SupplyChainBatch> findByBatchNumber(String facilityId, String batchNumber) {
        return batchRepository.findByFacilityIdAndBatchNumber(normalizeFacility(facilityId), batchNumber);
    }

    private String normalizeFacility(String facilityId) {
        return (facilityId == null || facilityId.isBlank()) ? "DEFAULT" : facilityId.trim();
    }
}
