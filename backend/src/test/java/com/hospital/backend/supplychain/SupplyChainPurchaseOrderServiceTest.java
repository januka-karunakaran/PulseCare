package com.hospital.backend.supplychain;

import com.hospital.backend.enums.PurchaseOrderStatus;
import com.hospital.backend.model.supplychain.SupplyChainPurchaseOrder;
import com.hospital.backend.repository.supplychain.SupplyChainPurchaseOrderRepository;
import com.hospital.backend.service.supplychain.SupplyChainPurchaseOrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SupplyChainPurchaseOrderServiceTest {

    @Mock
    private SupplyChainPurchaseOrderRepository poRepository;

    @InjectMocks
    private SupplyChainPurchaseOrderService service;

    @Test
    void calculatesSubtotalTaxAndGrandTotalOnCreation() {
        SupplyChainPurchaseOrder req = SupplyChainPurchaseOrder.builder()
                .supplierId("sup-1")
                .requisitionId("req-1")
                .items(List.of(SupplyChainPurchaseOrder.PurchaseOrderLine.builder()
                        .itemId("item-1").sku("SURG-01").orderedQuantity(new BigDecimal("10"))
                        .agreedUnitPriceLkr(new BigDecimal("500.00"))
                        .taxRatePercent(new BigDecimal("15"))
                        .build()))
                .build();

        when(poRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        SupplyChainPurchaseOrder po = service.createPurchaseOrder("FAC-1", req, "buyer-1");
        assertEquals(PurchaseOrderStatus.DRAFT, po.getStatus());
        assertEquals(new BigDecimal("5000.00"), po.getSubtotalLkr());
        assertEquals(new BigDecimal("750.00"), po.getTaxTotalLkr());
        assertEquals(new BigDecimal("5750.00"), po.getGrandTotalLkr());
        assertEquals("NOT_CONFIGURED", po.getSupplierDispatchStatus());
    }
}
