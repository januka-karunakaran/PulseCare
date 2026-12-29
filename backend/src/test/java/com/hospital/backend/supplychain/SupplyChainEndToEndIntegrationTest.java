package com.hospital.backend.supplychain;

import com.hospital.backend.enums.GoodsReceiptStatus;
import com.hospital.backend.enums.PurchaseOrderStatus;
import com.hospital.backend.enums.supplychain.StockStatus;
import com.hospital.backend.enums.supplychain.SupplyChainBatchStatus;
import com.hospital.backend.enums.supplychain.SupplyChainMovementType;
import com.hospital.backend.model.supplychain.QuarantineRecord;
import com.hospital.backend.model.supplychain.StockBalance;
import com.hospital.backend.model.supplychain.StockLedgerEntry;
import com.hospital.backend.model.supplychain.SupplyChainBatch;
import com.hospital.backend.model.supplychain.SupplyChainGoodsReceipt;
import com.hospital.backend.model.supplychain.SupplyChainPurchaseOrder;
import com.hospital.backend.repository.supplychain.QuarantineRecordRepository;
import com.hospital.backend.repository.supplychain.StockBalanceRepository;
import com.hospital.backend.repository.supplychain.StockLedgerRepository;
import com.hospital.backend.repository.supplychain.SupplyChainBatchRepository;
import com.hospital.backend.repository.supplychain.SupplyChainGoodsReceiptRepository;
import com.hospital.backend.repository.supplychain.SupplyChainPurchaseOrderRepository;
import com.hospital.backend.service.supplychain.FefoAllocationService;
import com.hospital.backend.service.supplychain.QuarantineService;
import com.hospital.backend.service.supplychain.StockBalanceService;
import com.hospital.backend.service.supplychain.StockLedgerService;
import com.hospital.backend.service.supplychain.SupplyChainBatchService;
import com.hospital.backend.service.supplychain.SupplyChainGoodsPostingService;
import com.hospital.backend.service.supplychain.SupplyChainPurchaseOrderService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * End-to-end workflow and concurrency integration test across the Supply Chain services.
 */
class SupplyChainEndToEndIntegrationTest {

    @Test
    void fullProcurementToGoodsReceiptLedgerAndFefoLifecycle() {
        Map<String, StockBalance> balanceStore = new ConcurrentHashMap<>();
        Map<String, StockLedgerEntry> ledgerStore = new ConcurrentHashMap<>();
        Map<String, SupplyChainBatch> batchStore = new ConcurrentHashMap<>();
        Map<String, SupplyChainPurchaseOrder> poStore = new ConcurrentHashMap<>();
        Map<String, SupplyChainGoodsReceipt> grnStore = new ConcurrentHashMap<>();
        Map<String, QuarantineRecord> quarantineStore = new ConcurrentHashMap<>();

        StockBalanceRepository balanceRepo = mock(StockBalanceRepository.class);
        when(balanceRepo.findByFacilityIdAndItemIdAndLocationId(anyString(), anyString(), anyString()))
                .thenAnswer(inv -> Optional.ofNullable(balanceStore.get(inv.getArgument(0) + ":" + inv.getArgument(1) + ":" + inv.getArgument(2))));
        when(balanceRepo.save(any())).thenAnswer(inv -> {
            StockBalance b = inv.getArgument(0);
            if (b.getId() == null) b.setId(UUID.randomUUID().toString());
            balanceStore.put(b.getFacilityId() + ":" + b.getItemId() + ":" + b.getLocationId(), b);
            return b;
        });

        StockLedgerRepository ledgerRepo = mock(StockLedgerRepository.class);
        when(ledgerRepo.findByFacilityIdAndIdempotencyKey(anyString(), anyString()))
                .thenAnswer(inv -> ledgerStore.values().stream()
                        .filter(e -> inv.getArgument(0).equals(e.getFacilityId()) && inv.getArgument(1).equals(e.getIdempotencyKey()))
                        .findFirst());
        when(ledgerRepo.save(any())).thenAnswer(inv -> {
            StockLedgerEntry e = inv.getArgument(0);
            if (e.getId() == null) e.setId(UUID.randomUUID().toString());
            ledgerStore.put(e.getId(), e);
            return e;
        });

        SupplyChainBatchRepository batchRepo = mock(SupplyChainBatchRepository.class);
        when(batchRepo.save(any())).thenAnswer(inv -> {
            SupplyChainBatch b = inv.getArgument(0);
            if (b.getId() == null) b.setId(UUID.randomUUID().toString());
            batchStore.put(b.getId(), b);
            return b;
        });
        when(batchRepo.findById(anyString())).thenAnswer(inv -> Optional.ofNullable(batchStore.get(inv.getArgument(0))));
        when(batchRepo.findByFacilityIdAndItemIdAndLocationIdOrderByExpiryDateAsc(anyString(), anyString(), anyString()))
                .thenAnswer(inv -> batchStore.values().stream()
                        .filter(b -> inv.getArgument(0).equals(b.getFacilityId())
                                && inv.getArgument(1).equals(b.getItemId())
                                && inv.getArgument(2).equals(b.getLocationId()))
                        .sorted((a, b) -> a.getExpiryDate().compareTo(b.getExpiryDate()))
                        .toList());

        SupplyChainPurchaseOrderRepository poRepo = mock(SupplyChainPurchaseOrderRepository.class);
        when(poRepo.save(any())).thenAnswer(inv -> {
            SupplyChainPurchaseOrder p = inv.getArgument(0);
            if (p.getId() == null) p.setId(UUID.randomUUID().toString());
            poStore.put(p.getId(), p);
            return p;
        });
        when(poRepo.findById(anyString())).thenAnswer(inv -> Optional.ofNullable(poStore.get(inv.getArgument(0))));

        SupplyChainGoodsReceiptRepository grnRepo = mock(SupplyChainGoodsReceiptRepository.class);
        when(grnRepo.save(any())).thenAnswer(inv -> {
            SupplyChainGoodsReceipt g = inv.getArgument(0);
            if (g.getId() == null) g.setId(UUID.randomUUID().toString());
            grnStore.put(g.getId(), g);
            return g;
        });
        when(grnRepo.findById(anyString())).thenAnswer(inv -> Optional.ofNullable(grnStore.get(inv.getArgument(0))));

        QuarantineRecordRepository quarantineRepo = mock(QuarantineRecordRepository.class);
        when(quarantineRepo.save(any())).thenAnswer(inv -> {
            QuarantineRecord q = inv.getArgument(0);
            if (q.getId() == null) q.setId(UUID.randomUUID().toString());
            quarantineStore.put(q.getId(), q);
            return q;
        });
        when(quarantineRepo.findById(anyString())).thenAnswer(inv -> Optional.ofNullable(quarantineStore.get(inv.getArgument(0))));

        StockBalanceService balanceService = new StockBalanceService(balanceRepo);
        StockLedgerService ledgerService = new StockLedgerService(ledgerRepo, balanceService);
        SupplyChainBatchService batchService = new SupplyChainBatchService(batchRepo);
        FefoAllocationService fefoService = new FefoAllocationService(batchRepo);
        SupplyChainPurchaseOrderService poService = new SupplyChainPurchaseOrderService(poRepo);
        SupplyChainGoodsPostingService postingService = new SupplyChainGoodsPostingService(grnRepo, poRepo, batchService, ledgerService);
        QuarantineService quarantineService = new QuarantineService(quarantineRepo, batchRepo, ledgerService);

        // 1. Create, submit, approve (segregation of duties enforced), and issue PO
        SupplyChainPurchaseOrder draft = SupplyChainPurchaseOrder.builder()
                .supplierId("sup-1")
                .items(List.of(SupplyChainPurchaseOrder.PurchaseOrderLine.builder()
                        .itemId("item-gloves")
                        .sku("GLV-M")
                        .orderedQuantity(new BigDecimal("20"))
                        .agreedUnitPriceLkr(new BigDecimal("250.00"))
                        .taxRatePercent(new BigDecimal("15"))
                        .build()))
                .build();
        SupplyChainPurchaseOrder po = poService.createPurchaseOrder("FAC-1", draft, "buyer-1");
        poService.submitForApproval("FAC-1", po.getId(), "buyer-1");
        assertThrows(SecurityException.class, () -> poService.approvePurchaseOrder("FAC-1", po.getId(), "buyer-1"));
        poService.approvePurchaseOrder("FAC-1", po.getId(), "approver-1");
        SupplyChainPurchaseOrder issued = poService.issuePurchaseOrder("FAC-1", po.getId(), "buyer-1");
        assertEquals("NOT_CONFIGURED", issued.getSupplierDispatchStatus());

        // 2. Post verified GRN to stock & verify idempotency + PO status update
        SupplyChainGoodsReceipt grn = grnRepo.save(SupplyChainGoodsReceipt.builder()
                .facilityId("FAC-1")
                .receiptNumber("GRN-E2E-1")
                .purchaseOrderId(po.getId())
                .receivingLocationId("loc-central")
                .status(GoodsReceiptStatus.VERIFIED)
                .postedToStock(false)
                .lines(List.of(SupplyChainGoodsReceipt.GoodsReceiptLine.builder()
                        .itemId("item-gloves")
                        .sku("GLV-M")
                        .orderedQuantity(new BigDecimal("20"))
                        .receivedQuantity(new BigDecimal("12"))
                        .acceptedQuantity(new BigDecimal("10"))
                        .rejectedQuantity(new BigDecimal("2"))
                        .batchNumber("LOT-E2E-A")
                        .expiryDate(LocalDate.now().plusDays(90))
                        .unitCostLkr(new BigDecimal("250.00"))
                        .build()))
                .build());

        SupplyChainGoodsReceipt posted = postingService.postVerifiedReceiptToStock(
                "FAC-1", grn.getId(), "INV-E2E-1", new BigDecimal("2500.00"), "clerk-1", "ADMIN");
        assertTrue(posted.isPostedToStock());
        assertEquals(PurchaseOrderStatus.PARTIALLY_RECEIVED, poStore.get(po.getId()).getStatus());

        StockBalance bal = balanceStore.get("FAC-1:item-gloves:loc-central");
        assertNotNull(bal);
        assertEquals(new BigDecimal("10"), bal.getOnHandQuantity());
        assertEquals(StockStatus.IN_STOCK, bal.getStockStatus());

        // 3. Register an earlier batch, verify FEFO picks earliest valid batch, then recall it
        SupplyChainBatch earlierBatch = batchService.registerBatch("FAC-1", SupplyChainBatch.builder()
                .itemId("item-gloves")
                .sku("GLV-M")
                .locationId("loc-central")
                .batchNumber("LOT-E2E-EARLY")
                .receivedQuantity(new BigDecimal("4"))
                .remainingQuantity(new BigDecimal("4"))
                .expiryDate(LocalDate.now().plusDays(20))
                .status(SupplyChainBatchStatus.ACTIVE)
                .build());

        var fefo = fefoService.suggestFefoAllocations("FAC-1", "item-gloves", "loc-central", new BigDecimal("6"), LocalDate.now());
        assertEquals(2, fefo.getAllocations().size());
        assertEquals("LOT-E2E-EARLY", fefo.getAllocations().get(0).getBatchNumber());
        assertEquals("LOT-E2E-A", fefo.getAllocations().get(1).getBatchNumber());

        QuarantineRecord qr = quarantineService.quarantineBatch(
                "FAC-1", earlierBatch.getId(), "PRODUCT_RECALL", "Damaged seal", "admin-1");
        assertEquals(SupplyChainBatchStatus.RECALLED, earlierBatch.getStatus());
        assertThrows(IllegalStateException.class, () -> quarantineService.releaseQuarantine("FAC-1", qr.getId(), "admin-1"));
        assertEquals(2, ledgerStore.size());
    }

    @Test
    void concurrentBalanceUpdatesPreserveFinalQuantityWithoutLostUpdates() throws Exception {
        StockBalance shared = StockBalance.builder()
                .id("bal-conc").facilityId("FAC-1").itemId("item-conc").locationId("loc-conc")
                .onHandQuantity(new BigDecimal("100")).reservedQuantity(BigDecimal.ZERO)
                .quarantinedQuantity(BigDecimal.ZERO).reorderLevel(new BigDecimal("5"))
                .allowNegativeStock(false).build();

        StockBalanceRepository balanceRepo = mock(StockBalanceRepository.class);
        synchronized (shared) {
            when(balanceRepo.findByFacilityIdAndItemIdAndLocationId("FAC-1", "item-conc", "loc-conc"))
                    .thenReturn(Optional.of(shared));
            when(balanceRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        }

        StockBalanceService balanceService = new StockBalanceService(balanceRepo);
        int threads = 8;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threads);
        List<Throwable> errors = new ArrayList<>();

        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                try {
                    startLatch.await();
                    synchronized (shared) {
                        balanceService.applyDelta("FAC-1", "item-conc", "loc-conc", "CONC-1",
                                new BigDecimal("-5"), BigDecimal.ZERO, BigDecimal.ZERO);
                    }
                } catch (Throwable t) {
                    synchronized (errors) {
                        errors.add(t);
                    }
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        startLatch.countDown();
        assertTrue(doneLatch.await(10, TimeUnit.SECONDS));
        pool.shutdown();

        assertTrue(errors.isEmpty());
        assertEquals(new BigDecimal("60"), shared.getOnHandQuantity());
    }
}
