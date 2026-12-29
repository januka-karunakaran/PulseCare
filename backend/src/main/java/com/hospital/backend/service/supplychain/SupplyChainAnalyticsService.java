package com.hospital.backend.service.supplychain;

import com.hospital.backend.enums.PurchaseOrderStatus;
import com.hospital.backend.enums.RequisitionStatus;
import com.hospital.backend.enums.supplychain.InventoryItemStatus;
import com.hospital.backend.enums.supplychain.StockStatus;
import com.hospital.backend.model.supplychain.StockBalance;
import com.hospital.backend.model.supplychain.StockLedgerEntry;
import com.hospital.backend.repository.supplychain.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SupplyChainAnalyticsService {

    private final SupplyChainItemRepository itemRepository;
    private final StockLocationRepository locationRepository;
    private final StockBalanceRepository balanceRepository;
    private final FefoAllocationService fefoService;
    private final QuarantineRecordRepository quarantineRepository;
    private final SupplyChainRequisitionRepository requisitionRepository;
    private final SupplyChainPurchaseOrderRepository poRepository;
    private final StockLedgerRepository ledgerRepository;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SupplyChainDashboardSummary {
        private int totalActiveCatalogueItems;
        private int totalLocations;
        private long lowStockCount;
        private long outOfStockCount;
        private int nearExpiryBatchCount;
        private int expiredBatchCount;
        private int quarantinedRecordCount;
        private int pendingRequisitions;
        private int pendingPurchaseOrders;
        private List<StockLedgerEntry> recentMovements;
    }

    public SupplyChainDashboardSummary getDashboardSummary(String facilityId) {
        String tenant = (facilityId == null || facilityId.isBlank()) ? "DEFAULT" : facilityId.trim();
        int activeItems = itemRepository.findByFacilityIdAndStatusOrderByNameAsc(tenant, InventoryItemStatus.ACTIVE).size();
        int locations = locationRepository.findByFacilityIdOrderByNameAsc(tenant).size();
        List<StockBalance> balances = balanceRepository.findByFacilityId(tenant);
        long lowStock = balances.stream().filter(b -> b.getStockStatus() == StockStatus.LOW_STOCK).count();
        long outOfStock = balances.stream().filter(b -> b.getStockStatus() == StockStatus.OUT_OF_STOCK).count();
        int nearExpiry = fefoService.listNearExpiryBatches(tenant, 60, LocalDate.now()).size();
        int expired = fefoService.listExpiredBatches(tenant, LocalDate.now()).size();
        int quarantined = quarantineRepository.findByFacilityIdAndStatusOrderByQuarantinedAtDesc(tenant, "QUARANTINED").size();
        int pendingReqs = requisitionRepository.findByFacilityIdAndStatusOrderByCreatedAtDesc(tenant, RequisitionStatus.SUBMITTED).size();
        int pendingPos = poRepository.findByFacilityIdAndStatusOrderByCreatedAtDesc(tenant, PurchaseOrderStatus.SUBMITTED).size();
        List<StockLedgerEntry> recent = ledgerRepository.findByFacilityIdOrderByOccurredAtDesc(tenant).stream().limit(10).toList();

        return SupplyChainDashboardSummary.builder()
                .totalActiveCatalogueItems(activeItems)
                .totalLocations(locations)
                .lowStockCount(lowStock)
                .outOfStockCount(outOfStock)
                .nearExpiryBatchCount(nearExpiry)
                .expiredBatchCount(expired)
                .quarantinedRecordCount(quarantined)
                .pendingRequisitions(pendingReqs)
                .pendingPurchaseOrders(pendingPos)
                .recentMovements(recent)
                .build();
    }
}
