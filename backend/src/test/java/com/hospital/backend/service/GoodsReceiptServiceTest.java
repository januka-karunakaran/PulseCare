package com.hospital.backend.service;

import com.hospital.backend.dto.procurement.GoodsReceiptItemRequest;
import com.hospital.backend.dto.procurement.GoodsReceiptResponseDTO;
import com.hospital.backend.dto.procurement.ReceiveGoodsRequest;
import com.hospital.backend.enums.*;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.*;
import com.hospital.backend.repository.*;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.impl.GoodsReceiptServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GoodsReceiptServiceTest {

    @Mock
    private GoodsReceiptNoteRepository grnRepository;
    @Mock
    private PurchaseOrderRepository poRepository;
    @Mock
    private PharmacyMedicineRepository medicineRepository;
    @Mock
    private PharmacyStockBatchRepository stockBatchRepository;
    @Mock
    private PharmacyStockMovementRepository stockMovementRepository;
    @Mock
    private AuthorizationService authz;
    @Mock
    private ClinicalAuditService auditService;
    @Mock
    private MongoTransactionManager transactionManager;

    @InjectMocks
    private GoodsReceiptServiceImpl grnService;

    private User pharmacistUser;
    private PurchaseOrder approvedPo;

    @BeforeEach
    void setUp() {
        pharmacistUser = User.builder()
                .id("pharm-1")
                .fullName("Kamal Perera")
                .role(Role.PHARMACIST)
                .build();

        PurchaseOrderItem item = PurchaseOrderItem.builder()
                .lineItemId("line-1")
                .medicineId("med-1")
                .medicineCode("MED-PARA-500")
                .medicineName("Paracetamol")
                .unit("TABLET")
                .orderedQuantity(1000.0)
                .receivedQuantity(0.0)
                .remainingQuantity(1000.0)
                .agreedUnitCost(new BigDecimal("5.00"))
                .build();

        approvedPo = PurchaseOrder.builder()
                .id("po-1")
                .poNumber("PO-2026-00001")
                .supplierId("sup-1")
                .supplierName("Lanka Pharma")
                .status(PurchaseOrderStatus.APPROVED)
                .items(new ArrayList<>(List.of(item)))
                .build();

        TransactionStatus mockStatus = mock(TransactionStatus.class);
        lenient().when(transactionManager.getTransaction(any(TransactionDefinition.class))).thenReturn(mockStatus);
        lenient().doNothing().when(transactionManager).commit(any(TransactionStatus.class));
        lenient().doNothing().when(transactionManager).rollback(any(TransactionStatus.class));
    }

    @Test
    @DisplayName("Receive Goods: Full receipt creates batch, movement ledger, and closes PO to RECEIVED")
    void testReceiveGoods_FullReceipt_Success() {
        when(authz.canManageProcurement()).thenReturn(true);
        when(authz.getCurrentUser()).thenReturn(pharmacistUser);
        when(grnRepository.findByIdempotencyKey("KEY-123")).thenReturn(Optional.empty());
        when(poRepository.findById("po-1")).thenReturn(Optional.of(approvedPo));
        when(stockBatchRepository.save(any(PharmacyStockBatch.class))).thenAnswer(i -> {
            PharmacyStockBatch b = i.getArgument(0);
            b.setId("batch-saved-1");
            return b;
        });
        when(grnRepository.save(any(GoodsReceiptNote.class))).thenAnswer(i -> {
            GoodsReceiptNote g = i.getArgument(0);
            g.setId("grn-saved-1");
            return g;
        });

        ReceiveGoodsRequest req = ReceiveGoodsRequest.builder()
                .purchaseOrderId("po-1")
                .idempotencyKey("KEY-123")
                .deliveryNoteNumber("DEL-999")
                .items(List.of(GoodsReceiptItemRequest.builder()
                        .lineItemId("line-1")
                        .medicineId("med-1")
                        .receivedQuantity(1000.0)
                        .batchNumber("BATCH-A100")
                        .expiryDate(Instant.now().plus(365, ChronoUnit.DAYS))
                        .inspectionOutcome(InspectionOutcome.PASSED)
                        .build()))
                .build();

        GoodsReceiptResponseDTO res = grnService.receiveGoods(req);

        assertNotNull(res);
        assertEquals(GoodsReceiptStatus.RECEIVED, res.getStatus());
        assertEquals(1000.0, res.getTotalAcceptedQuantity());
        assertEquals(new BigDecimal("5000.00"), res.getTotalCost());

        // Assert PO status updated to RECEIVED
        assertEquals(PurchaseOrderStatus.RECEIVED, approvedPo.getStatus());
        assertEquals(1000.0, approvedPo.getItems().get(0).getReceivedQuantity());
        assertEquals(0.0, approvedPo.getItems().get(0).getRemainingQuantity());

        // Assert stock movement created
        verify(stockMovementRepository).save(argThat(m ->
                m.getMovementType() == StockMovementType.STOCK_RECEIVED &&
                m.getQuantity() == 1000.0 &&
                m.getUnitCost().equals(new BigDecimal("5.00"))));

        // Assert batch created with AVAILABLE status
        verify(stockBatchRepository).save(argThat(b ->
                b.getStatus() == BatchStatus.AVAILABLE &&
                b.getQuantityAvailable() == 1000.0));
    }

    @Test
    @DisplayName("Receive Goods: Partial receipt transitions PO to PARTIALLY_RECEIVED")
    void testReceiveGoods_PartialReceipt_TransitionsToPartiallyReceived() {
        when(authz.canManageProcurement()).thenReturn(true);
        when(authz.getCurrentUser()).thenReturn(pharmacistUser);
        when(grnRepository.findByIdempotencyKey("KEY-PARTIAL")).thenReturn(Optional.empty());
        when(poRepository.findById("po-1")).thenReturn(Optional.of(approvedPo));
        when(stockBatchRepository.save(any(PharmacyStockBatch.class))).thenAnswer(i -> i.getArgument(0));
        when(grnRepository.save(any(GoodsReceiptNote.class))).thenAnswer(i -> i.getArgument(0));

        ReceiveGoodsRequest req = ReceiveGoodsRequest.builder()
                .purchaseOrderId("po-1")
                .idempotencyKey("KEY-PARTIAL")
                .items(List.of(GoodsReceiptItemRequest.builder()
                        .lineItemId("line-1")
                        .medicineId("med-1")
                        .receivedQuantity(400.0)
                        .batchNumber("BATCH-PART-1")
                        .expiryDate(Instant.now().plus(180, ChronoUnit.DAYS))
                        .build()))
                .build();

        GoodsReceiptResponseDTO res = grnService.receiveGoods(req);

        assertNotNull(res);
        assertEquals(PurchaseOrderStatus.PARTIALLY_RECEIVED, approvedPo.getStatus());
        assertEquals(400.0, approvedPo.getItems().get(0).getReceivedQuantity());
        assertEquals(600.0, approvedPo.getItems().get(0).getRemainingQuantity());
    }

    @Test
    @DisplayName("Receive Goods: Rejects over-receipt exceeding PO remaining quantity")
    void testReceiveGoods_OverReceipt_ThrowsBadRequest() {
        when(authz.canManageProcurement()).thenReturn(true);
        when(grnRepository.findByIdempotencyKey("KEY-OVER")).thenReturn(Optional.empty());
        when(poRepository.findById("po-1")).thenReturn(Optional.of(approvedPo));

        // Trying to receive 1500 when remaining is 1000
        ReceiveGoodsRequest req = ReceiveGoodsRequest.builder()
                .purchaseOrderId("po-1")
                .idempotencyKey("KEY-OVER")
                .items(List.of(GoodsReceiptItemRequest.builder()
                        .lineItemId("line-1")
                        .medicineId("med-1")
                        .receivedQuantity(1500.0)
                        .batchNumber("BATCH-OVER")
                        .expiryDate(Instant.now().plus(300, ChronoUnit.DAYS))
                        .build()))
                .build();

        BadRequestException ex = assertThrows(BadRequestException.class, () -> grnService.receiveGoods(req));
        assertTrue(ex.getMessage().contains("Over-receipt violation"));
        verify(stockBatchRepository, never()).save(any());
    }

    @Test
    @DisplayName("Receive Goods: Expired lot is quarantined and not made available")
    void testReceiveGoods_ExpiredBatch_ForcesQuarantine() {
        when(authz.canManageProcurement()).thenReturn(true);
        when(authz.getCurrentUser()).thenReturn(pharmacistUser);
        when(grnRepository.findByIdempotencyKey("KEY-EXP")).thenReturn(Optional.empty());
        when(poRepository.findById("po-1")).thenReturn(Optional.of(approvedPo));
        when(stockBatchRepository.save(any(PharmacyStockBatch.class))).thenAnswer(i -> i.getArgument(0));
        when(grnRepository.save(any(GoodsReceiptNote.class))).thenAnswer(i -> i.getArgument(0));

        // Expired yesterday
        ReceiveGoodsRequest req = ReceiveGoodsRequest.builder()
                .purchaseOrderId("po-1")
                .idempotencyKey("KEY-EXP")
                .items(List.of(GoodsReceiptItemRequest.builder()
                        .lineItemId("line-1")
                        .medicineId("med-1")
                        .receivedQuantity(200.0)
                        .batchNumber("BATCH-EXP-01")
                        .expiryDate(Instant.now().minus(1, ChronoUnit.DAYS))
                        .build()))
                .build();

        GoodsReceiptResponseDTO res = grnService.receiveGoods(req);

        assertNotNull(res);
        // Batch must be saved as QUARANTINED with 0 quantity available
        verify(stockBatchRepository).save(argThat(b ->
                b.getStatus() == BatchStatus.QUARANTINED &&
                b.getQuantityAvailable() == 0.0));

        // Stock movement must be recorded as STOCK_QUARANTINED
        verify(stockMovementRepository).save(argThat(m ->
                m.getMovementType() == StockMovementType.STOCK_QUARANTINED));
    }

    @Test
    @DisplayName("Receive Goods: Idempotent replay returns existing GRN without re-crediting")
    void testReceiveGoods_IdempotencyReplay_ReturnsExisting() {
        GoodsReceiptNote existingGrn = GoodsReceiptNote.builder()
                .id("grn-existing-1")
                .grnNumber("GRN-2026-00001")
                .idempotencyKey("KEY-IDEMPOTENT")
                .status(GoodsReceiptStatus.RECEIVED)
                .totalAcceptedQuantity(500.0)
                .totalCost(new BigDecimal("2500.00"))
                .build();

        when(authz.canManageProcurement()).thenReturn(true);
        when(grnRepository.findByIdempotencyKey("KEY-IDEMPOTENT")).thenReturn(Optional.of(existingGrn));

        ReceiveGoodsRequest req = ReceiveGoodsRequest.builder()
                .purchaseOrderId("po-1")
                .idempotencyKey("KEY-IDEMPOTENT")
                .items(List.of(GoodsReceiptItemRequest.builder()
                        .lineItemId("line-1")
                        .medicineId("med-1")
                        .receivedQuantity(500.0)
                        .batchNumber("BATCH-1")
                        .expiryDate(Instant.now().plus(100, ChronoUnit.DAYS))
                        .build()))
                .build();

        GoodsReceiptResponseDTO res = grnService.receiveGoods(req);

        assertNotNull(res);
        assertEquals("grn-existing-1", res.getId());
        assertEquals("GRN-2026-00001", res.getGrnNumber());

        // Zero additional database writes
        verify(stockBatchRepository, never()).save(any());
        verify(stockMovementRepository, never()).save(any());
        verify(poRepository, never()).save(any());
    }
}
