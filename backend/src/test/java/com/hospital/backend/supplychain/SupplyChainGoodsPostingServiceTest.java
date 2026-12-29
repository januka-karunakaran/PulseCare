package com.hospital.backend.supplychain;

import com.hospital.backend.enums.GoodsReceiptStatus;
import com.hospital.backend.enums.PurchaseOrderStatus;
import com.hospital.backend.enums.supplychain.SupplyChainMovementType;
import com.hospital.backend.model.supplychain.SupplyChainBatch;
import com.hospital.backend.model.supplychain.SupplyChainGoodsReceipt;
import com.hospital.backend.model.supplychain.SupplyChainPurchaseOrder;
import com.hospital.backend.repository.supplychain.SupplyChainGoodsReceiptRepository;
import com.hospital.backend.repository.supplychain.SupplyChainPurchaseOrderRepository;
import com.hospital.backend.service.supplychain.StockLedgerService;
import com.hospital.backend.service.supplychain.SupplyChainBatchService;
import com.hospital.backend.service.supplychain.SupplyChainGoodsPostingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SupplyChainGoodsPostingServiceTest {

    @Mock
    private SupplyChainGoodsReceiptRepository grnRepository;
    @Mock
    private SupplyChainPurchaseOrderRepository poRepository;
    @Mock
    private SupplyChainBatchService batchService;
    @Mock
    private StockLedgerService ledgerService;

    @InjectMocks
    private SupplyChainGoodsPostingService postingService;

    @Test
    void postsVerifiedReceiptToBatchAndLedgerUpdatesPoAndDetectsInvoiceDiscrepancy() {
        SupplyChainGoodsReceipt grn = SupplyChainGoodsReceipt.builder()
                .id("grn-1").facilityId("FAC-1").receiptNumber("GRN-100").purchaseOrderId("po-1")
                .receivingLocationId("loc-central").status(GoodsReceiptStatus.VERIFIED).postedToStock(false)
                .lines(List.of(SupplyChainGoodsReceipt.GoodsReceiptLine.builder()
                        .itemId("item-1").sku("SKU-1").orderedQuantity(new BigDecimal("10"))
                        .receivedQuantity(new BigDecimal("6")).acceptedQuantity(new BigDecimal("5"))
                        .rejectedQuantity(new BigDecimal("1")).batchNumber("B-01")
                        .unitCostLkr(new BigDecimal("100.00")).build()))
                .build();
        SupplyChainPurchaseOrder po = SupplyChainPurchaseOrder.builder()
                .id("po-1").facilityId("FAC-1").status(PurchaseOrderStatus.APPROVED)
                .items(List.of(SupplyChainPurchaseOrder.PurchaseOrderLine.builder()
                        .itemId("item-1").orderedQuantity(new BigDecimal("10")).receivedQuantity(BigDecimal.ZERO).build()))
                .build();

        when(grnRepository.findById("grn-1")).thenReturn(Optional.of(grn));
        when(poRepository.findById("po-1")).thenReturn(Optional.of(po));
        when(batchService.registerBatch(eq("FAC-1"), any())).thenReturn(SupplyChainBatch.builder().id("batch-1").build());
        when(grnRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        SupplyChainGoodsReceipt posted = postingService.postVerifiedReceiptToStock(
                "FAC-1", "grn-1", "INV-900", new BigDecimal("550.00"), "clerk-1", "ADMIN");

        assertTrue(posted.isPostedToStock());
        assertNotNull(posted.getInvoiceDiscrepancyNotes());
        assertEquals(PurchaseOrderStatus.PARTIALLY_RECEIVED, po.getStatus());
        verify(ledgerService).recordMovement(
                eq("FAC-1"), eq("item-1"), eq("SKU-1"), eq("loc-central"), eq("batch-1"),
                eq(SupplyChainMovementType.RECEIPT), eq(new BigDecimal("5")), eq(new BigDecimal("100.00")),
                eq("GRN"), eq("grn-1"), any(), eq("clerk-1"), eq("ADMIN"), eq("PO_GOODS_RECEIPT"));
    }
}
