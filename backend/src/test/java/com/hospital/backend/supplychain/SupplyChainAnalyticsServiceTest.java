package com.hospital.backend.supplychain;

import com.hospital.backend.enums.PurchaseOrderStatus;
import com.hospital.backend.enums.RequisitionStatus;
import com.hospital.backend.enums.supplychain.InventoryItemStatus;
import com.hospital.backend.enums.supplychain.StockStatus;
import com.hospital.backend.model.supplychain.StockBalance;
import com.hospital.backend.model.supplychain.SupplyChainItem;
import com.hospital.backend.repository.supplychain.*;
import com.hospital.backend.service.supplychain.FefoAllocationService;
import com.hospital.backend.service.supplychain.SupplyChainAnalyticsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SupplyChainAnalyticsServiceTest {

    @Mock private SupplyChainItemRepository itemRepository;
    @Mock private StockLocationRepository locationRepository;
    @Mock private StockBalanceRepository balanceRepository;
    @Mock private FefoAllocationService fefoService;
    @Mock private QuarantineRecordRepository quarantineRepository;
    @Mock private SupplyChainRequisitionRepository requisitionRepository;
    @Mock private SupplyChainPurchaseOrderRepository poRepository;
    @Mock private StockLedgerRepository ledgerRepository;

    @InjectMocks
    private SupplyChainAnalyticsService service;

    @Test
    void aggregatesTenantScopedDashboardMetrics() {
        when(itemRepository.findByFacilityIdAndStatusOrderByNameAsc("FAC-1", InventoryItemStatus.ACTIVE))
                .thenReturn(List.of(new SupplyChainItem(), new SupplyChainItem()));
        when(locationRepository.findByFacilityIdOrderByNameAsc("FAC-1")).thenReturn(List.of());
        when(balanceRepository.findByFacilityId("FAC-1")).thenReturn(List.of(
                StockBalance.builder().stockStatus(StockStatus.LOW_STOCK).build(),
                StockBalance.builder().stockStatus(StockStatus.OUT_OF_STOCK).build()));
        when(fefoService.listNearExpiryBatches(eq("FAC-1"), eq(60), any())).thenReturn(List.of());
        when(fefoService.listExpiredBatches(eq("FAC-1"), any())).thenReturn(List.of());
        when(quarantineRepository.findByFacilityIdAndStatusOrderByQuarantinedAtDesc("FAC-1", "QUARANTINED")).thenReturn(List.of());
        when(requisitionRepository.findByFacilityIdAndStatusOrderByCreatedAtDesc("FAC-1", RequisitionStatus.SUBMITTED)).thenReturn(List.of());
        when(poRepository.findByFacilityIdAndStatusOrderByCreatedAtDesc("FAC-1", PurchaseOrderStatus.SUBMITTED)).thenReturn(List.of());
        when(ledgerRepository.findByFacilityIdOrderByOccurredAtDesc("FAC-1")).thenReturn(List.of());

        var summary = service.getDashboardSummary("FAC-1");
        assertEquals(2, summary.getTotalActiveCatalogueItems());
        assertEquals(1L, summary.getLowStockCount());
        assertEquals(1L, summary.getOutOfStockCount());
    }
}
