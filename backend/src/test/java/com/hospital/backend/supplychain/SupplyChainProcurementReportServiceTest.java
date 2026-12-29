package com.hospital.backend.supplychain;

import com.hospital.backend.enums.PurchaseOrderStatus;
import com.hospital.backend.model.supplychain.SupplyChainGoodsReceipt;
import com.hospital.backend.model.supplychain.SupplyChainPurchaseOrder;
import com.hospital.backend.repository.supplychain.SupplyChainGoodsReceiptRepository;
import com.hospital.backend.repository.supplychain.SupplyChainPurchaseOrderRepository;
import com.hospital.backend.service.supplychain.SupplyChainProcurementReportService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SupplyChainProcurementReportServiceTest {

    @Mock
    private SupplyChainPurchaseOrderRepository poRepository;
    @Mock
    private SupplyChainGoodsReceiptRepository grnRepository;

    @InjectMocks
    private SupplyChainProcurementReportService service;

    @Test
    void computesRejectionRateAndCycleTimeFromRecordedData() {
        Instant created = Instant.now().minus(48, ChronoUnit.HOURS);
        SupplyChainPurchaseOrder po = SupplyChainPurchaseOrder.builder()
                .id("po-1").status(PurchaseOrderStatus.PARTIALLY_RECEIVED).createdAt(created).build();
        SupplyChainGoodsReceipt grn = SupplyChainGoodsReceipt.builder()
                .purchaseOrderId("po-1").receivedAt(created.plus(24, ChronoUnit.HOURS))
                .lines(List.of(SupplyChainGoodsReceipt.GoodsReceiptLine.builder()
                        .receivedQuantity(new BigDecimal("20")).rejectedQuantity(new BigDecimal("2"))
                        .damagedQuantity(BigDecimal.ZERO).build()))
                .build();

        when(poRepository.findByFacilityIdOrderByCreatedAtDesc("FAC-1")).thenReturn(List.of(po));
        when(grnRepository.findByFacilityIdOrderByReceivedAtDesc("FAC-1")).thenReturn(List.of(grn));

        var report = service.buildReport("FAC-1", null);
        assertEquals(1, report.getPartialDeliveryCount());
        assertEquals(new BigDecimal("10.00"), report.getRejectionRatePercent());
        assertEquals(24.0, report.getAverageCycleHours());
    }
}
