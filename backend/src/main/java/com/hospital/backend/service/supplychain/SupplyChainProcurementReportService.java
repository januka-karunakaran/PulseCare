package com.hospital.backend.service.supplychain;

import com.hospital.backend.enums.PurchaseOrderStatus;
import com.hospital.backend.model.supplychain.SupplyChainGoodsReceipt;
import com.hospital.backend.model.supplychain.SupplyChainPurchaseOrder;
import com.hospital.backend.repository.supplychain.SupplyChainGoodsReceiptRepository;
import com.hospital.backend.repository.supplychain.SupplyChainPurchaseOrderRepository;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SupplyChainProcurementReportService {

    private final SupplyChainPurchaseOrderRepository poRepository;
    private final SupplyChainGoodsReceiptRepository grnRepository;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProcurementPerformanceReport {
        private Map<PurchaseOrderStatus, Long> poCountByStatus;
        private int totalPurchaseOrders;
        private int partialDeliveryCount;
        private int fullDeliveryCount;
        private BigDecimal totalReceivedUnits;
        private BigDecimal totalRejectedOrDamagedUnits;
        private BigDecimal rejectionRatePercent;
        private Double averageCycleHours;
    }

    public ProcurementPerformanceReport buildReport(String facilityId, String supplierId) {
        String tenant = (facilityId == null || facilityId.isBlank()) ? "DEFAULT" : facilityId.trim();
        List<SupplyChainPurchaseOrder> pos = (supplierId != null && !supplierId.isBlank())
                ? poRepository.findByFacilityIdAndSupplierIdOrderByCreatedAtDesc(tenant, supplierId)
                : poRepository.findByFacilityIdOrderByCreatedAtDesc(tenant);

        Map<PurchaseOrderStatus, Long> byStatus = new EnumMap<>(PurchaseOrderStatus.class);
        int partial = 0;
        int full = 0;
        for (SupplyChainPurchaseOrder po : pos) {
            byStatus.merge(po.getStatus(), 1L, Long::sum);
            if (po.getStatus() == PurchaseOrderStatus.PARTIALLY_RECEIVED) partial++;
            if (po.getStatus() == PurchaseOrderStatus.RECEIVED) full++;
        }

        List<SupplyChainGoodsReceipt> receipts = grnRepository.findByFacilityIdOrderByReceivedAtDesc(tenant).stream()
                .filter(g -> supplierId == null || supplierId.isBlank() || supplierId.equals(g.getSupplierId()))
                .toList();

        BigDecimal received = BigDecimal.ZERO;
        BigDecimal rejected = BigDecimal.ZERO;
        for (SupplyChainGoodsReceipt g : receipts) {
            if (g.getLines() == null) continue;
            for (SupplyChainGoodsReceipt.GoodsReceiptLine line : g.getLines()) {
                if (line.getReceivedQuantity() != null) received = received.add(line.getReceivedQuantity());
                if (line.getRejectedQuantity() != null) rejected = rejected.add(line.getRejectedQuantity());
                if (line.getDamagedQuantity() != null) rejected = rejected.add(line.getDamagedQuantity());
            }
        }

        BigDecimal rejectionRate = received.compareTo(BigDecimal.ZERO) > 0
                ? rejected.multiply(new BigDecimal("100")).divide(received, 2, RoundingMode.HALF_UP)
                : null;

        List<Long> cycleHours = receipts.stream()
                .map(g -> {
                    SupplyChainPurchaseOrder matched = pos.stream()
                            .filter(p -> p.getId() != null && p.getId().equals(g.getPurchaseOrderId()))
                            .findFirst().orElse(null);
                    if (matched == null || matched.getCreatedAt() == null || g.getReceivedAt() == null) return null;
                    return Duration.between(matched.getCreatedAt(), g.getReceivedAt()).toHours();
                })
                .filter(h -> h != null && h >= 0)
                .toList();

        Double avgCycle = cycleHours.isEmpty() ? null
                : cycleHours.stream().mapToLong(Long::longValue).average().orElse(0.0);

        return ProcurementPerformanceReport.builder()
                .poCountByStatus(byStatus)
                .totalPurchaseOrders(pos.size())
                .partialDeliveryCount(partial)
                .fullDeliveryCount(full)
                .totalReceivedUnits(received)
                .totalRejectedOrDamagedUnits(rejected)
                .rejectionRatePercent(rejectionRate)
                .averageCycleHours(avgCycle)
                .build();
    }
}
