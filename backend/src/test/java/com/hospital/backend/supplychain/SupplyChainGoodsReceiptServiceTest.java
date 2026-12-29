package com.hospital.backend.supplychain;

import com.hospital.backend.enums.GoodsReceiptStatus;
import com.hospital.backend.enums.InspectionOutcome;
import com.hospital.backend.enums.PurchaseOrderStatus;
import com.hospital.backend.model.supplychain.SupplyChainGoodsReceipt;
import com.hospital.backend.model.supplychain.SupplyChainPurchaseOrder;
import com.hospital.backend.repository.supplychain.SupplyChainGoodsReceiptRepository;
import com.hospital.backend.repository.supplychain.SupplyChainPurchaseOrderRepository;
import com.hospital.backend.service.supplychain.SupplyChainGoodsReceiptService;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SupplyChainGoodsReceiptServiceTest {

    @Mock
    private SupplyChainGoodsReceiptRepository grnRepository;
    @Mock
    private SupplyChainPurchaseOrderRepository poRepository;

    @InjectMocks
    private SupplyChainGoodsReceiptService service;

    @Test
    void recordsPartialReceiptAgainstApprovedPoAndBlocksDraftPo() {
        SupplyChainPurchaseOrder draftPo = SupplyChainPurchaseOrder.builder()
                .id("po-draft").facilityId("FAC-1").status(PurchaseOrderStatus.DRAFT).build();
        when(poRepository.findById("po-draft")).thenReturn(Optional.of(draftPo));

        SupplyChainGoodsReceipt badReq = SupplyChainGoodsReceipt.builder()
                .purchaseOrderId("po-draft")
                .lines(List.of(SupplyChainGoodsReceipt.GoodsReceiptLine.builder()
                        .itemId("item-1").receivedQuantity(new BigDecimal("5")).build()))
                .build();
        assertThrows(IllegalStateException.class, () -> service.recordReceipt("FAC-1", badReq, "clerk-1"));

        SupplyChainPurchaseOrder approvedPo = SupplyChainPurchaseOrder.builder()
                .id("po-ok").facilityId("FAC-1").poNumber("PO-100").supplierId("sup-1")
                .targetLocationId("loc-central").status(PurchaseOrderStatus.APPROVED).build();
        when(poRepository.findById("po-ok")).thenReturn(Optional.of(approvedPo));
        when(grnRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        SupplyChainGoodsReceipt okReq = SupplyChainGoodsReceipt.builder()
                .purchaseOrderId("po-ok").supplierDeliveryRef("DN-55")
                .lines(List.of(SupplyChainGoodsReceipt.GoodsReceiptLine.builder()
                        .itemId("item-1").orderedQuantity(new BigDecimal("10"))
                        .receivedQuantity(new BigDecimal("6")).batchNumber("B-01").build()))
                .build();

        SupplyChainGoodsReceipt saved = service.recordReceipt("FAC-1", okReq, "clerk-1");
        saved.setId("grn-1");
        assertEquals(GoodsReceiptStatus.RECEIVED, saved.getStatus());
        assertFalse(saved.isPostedToStock());
        assertEquals("loc-central", saved.getReceivingLocationId());

        when(grnRepository.findById("grn-1")).thenReturn(Optional.of(saved));
        SupplyChainGoodsReceipt.GoodsReceiptLine inspectedLine = SupplyChainGoodsReceipt.GoodsReceiptLine.builder()
                .itemId("item-1").acceptedQuantity(new BigDecimal("4"))
                .rejectedQuantity(new BigDecimal("1")).damagedQuantity(new BigDecimal("1"))
                .discrepancyNotes("1 crushed carton, 1 short").build();
        SupplyChainGoodsReceipt inspected = service.inspectReceipt("FAC-1", "grn-1", List.of(inspectedLine), "Partial damage", "qa-1");
        assertEquals(GoodsReceiptStatus.VERIFIED, inspected.getStatus());
        assertEquals(InspectionOutcome.QUARANTINED, inspected.getLines().get(0).getInspectionOutcome());
    }
}
