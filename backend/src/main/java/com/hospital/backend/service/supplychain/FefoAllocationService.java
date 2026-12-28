package com.hospital.backend.service.supplychain;

import com.hospital.backend.enums.supplychain.SupplyChainBatchStatus;
import com.hospital.backend.model.supplychain.SupplyChainBatch;
import com.hospital.backend.repository.supplychain.SupplyChainBatchRepository;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FefoAllocationService {

    private final SupplyChainBatchRepository batchRepository;

    @Data
    @AllArgsConstructor
    public static class FefoAllocationLine {
        private String batchId;
        private String batchNumber;
        private LocalDate expiryDate;
        private BigDecimal allocatedQuantity;
    }

    @Data
    @AllArgsConstructor
    public static class FefoSuggestionResult {
        private List<FefoAllocationLine> allocations;
        private BigDecimal allocatedTotal;
        private BigDecimal shortfallQuantity;
    }

    public FefoSuggestionResult suggestFefoAllocations(
            String facilityId,
            String itemId,
            String locationId,
            BigDecimal requestedQuantity,
            LocalDate asOfDate) {
        if (requestedQuantity == null || requestedQuantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Requested quantity must be strictly positive");
        }
        LocalDate refDate = asOfDate != null ? asOfDate : LocalDate.now();
        String tenant = normalizeFacility(facilityId);

        List<SupplyChainBatch> eligible = batchRepository
                .findByFacilityIdAndItemIdAndLocationIdOrderByExpiryDateAsc(tenant, itemId, locationId)
                .stream()
                .filter(b -> b.getStatus() == SupplyChainBatchStatus.ACTIVE)
                .filter(b -> b.getRemainingQuantity() != null && b.getRemainingQuantity().compareTo(BigDecimal.ZERO) > 0)
                .filter(b -> b.getExpiryDate() == null || b.getExpiryDate().isAfter(refDate))
                .sorted(Comparator.comparing(SupplyChainBatch::getExpiryDate, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();

        BigDecimal remainingNeed = requestedQuantity;
        BigDecimal allocatedTotal = BigDecimal.ZERO;
        List<FefoAllocationLine> lines = new ArrayList<>();

        for (SupplyChainBatch batch : eligible) {
            if (remainingNeed.compareTo(BigDecimal.ZERO) <= 0) break;
            BigDecimal take = batch.getRemainingQuantity().min(remainingNeed);
            lines.add(new FefoAllocationLine(batch.getId(), batch.getBatchNumber(), batch.getExpiryDate(), take));
            remainingNeed = remainingNeed.subtract(take);
            allocatedTotal = allocatedTotal.add(take);
        }

        return new FefoSuggestionResult(lines, allocatedTotal, remainingNeed.max(BigDecimal.ZERO));
    }

    public List<SupplyChainBatch> listExpiredBatches(String facilityId, LocalDate asOfDate) {
        LocalDate refDate = asOfDate != null ? asOfDate : LocalDate.now();
        return batchRepository.findByFacilityIdAndStatusAndExpiryDateBefore(
                normalizeFacility(facilityId), SupplyChainBatchStatus.ACTIVE, refDate.plusDays(1));
    }

    public List<SupplyChainBatch> listNearExpiryBatches(String facilityId, int warningDays, LocalDate asOfDate) {
        if (warningDays < 1) {
            throw new IllegalArgumentException("Warning period days must be >= 1");
        }
        LocalDate refDate = asOfDate != null ? asOfDate : LocalDate.now();
        return batchRepository.findByFacilityIdAndStatusAndExpiryDateBetween(
                normalizeFacility(facilityId), SupplyChainBatchStatus.ACTIVE, refDate.plusDays(1), refDate.plusDays(warningDays));
    }

    private String normalizeFacility(String facilityId) {
        return (facilityId == null || facilityId.isBlank()) ? "DEFAULT" : facilityId.trim();
    }
}
