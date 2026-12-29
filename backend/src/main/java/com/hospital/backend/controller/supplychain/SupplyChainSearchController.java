package com.hospital.backend.controller.supplychain;

import com.hospital.backend.enums.PurchaseOrderStatus;
import com.hospital.backend.enums.SupplierStatus;
import com.hospital.backend.enums.supplychain.InventoryClassification;
import com.hospital.backend.enums.supplychain.InventoryItemStatus;
import com.hospital.backend.enums.supplychain.StockStatus;
import com.hospital.backend.model.supplychain.*;
import com.hospital.backend.service.supplychain.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/supply-chain/search")
@RequiredArgsConstructor
public class SupplyChainSearchController {

    private final SupplyChainCatalogueService catalogueService;
    private final StockBalanceService balanceService;
    private final SupplyChainBatchService batchService;
    private final FefoAllocationService fefoService;
    private final SupplyChainSupplierService supplierService;
    private final SupplyChainPurchaseOrderService poService;
    private final StockLedgerService ledgerService;

    @GetMapping("/items")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH', 'DOCTOR')")
    public ResponseEntity<List<SupplyChainItem>> searchItems(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam(required = false) InventoryClassification classification,
            @RequestParam(required = false) InventoryItemStatus status,
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(paginate(catalogueService.listItems(facilityId, classification, status, query), page, size));
    }

    @GetMapping("/stock")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<List<StockBalance>> searchStock(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam String locationId,
            @RequestParam(required = false) StockStatus stockStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        List<StockBalance> filtered = balanceService.listByLocation(facilityId, locationId).stream()
                .filter(b -> stockStatus == null || b.getStockStatus() == stockStatus)
                .toList();
        return ResponseEntity.ok(paginate(filtered, page, size));
    }

    @GetMapping("/batches/{batchNumber}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<List<SupplyChainBatch>> searchBatches(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String batchNumber) {
        return ResponseEntity.ok(batchService.findByBatchNumber(facilityId, batchNumber));
    }

    @GetMapping("/expiring")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<List<SupplyChainBatch>> searchExpiring(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam(defaultValue = "60") int withinDays) {
        return ResponseEntity.ok(fefoService.listNearExpiryBatches(facilityId, withinDays, LocalDate.now()));
    }

    @GetMapping("/suppliers")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<SupplyChainSupplier>> searchSuppliers(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam(required = false) SupplierStatus status,
            @RequestParam(required = false) String query) {
        String q = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";
        List<SupplyChainSupplier> list = supplierService.listSuppliers(facilityId, status).stream()
                .filter(s -> q.isEmpty()
                        || (s.getName() != null && s.getName().toLowerCase(Locale.ROOT).contains(q))
                        || (s.getSupplierCode() != null && s.getSupplierCode().toLowerCase(Locale.ROOT).contains(q)))
                .toList();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/purchase-orders")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<SupplyChainPurchaseOrder>> searchPurchaseOrders(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam(required = false) PurchaseOrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(paginate(poService.list(facilityId, status), page, size));
    }

    @GetMapping("/movements")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<List<StockLedgerEntry>> searchMovements(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam(required = false) String locationId,
            @RequestParam(required = false) String itemId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        List<StockLedgerEntry> entries = (locationId != null && !locationId.isBlank())
                ? ledgerService.listByLocation(facilityId, locationId)
                : (itemId != null && !itemId.isBlank()
                ? ledgerService.listByItem(facilityId, itemId)
                : ledgerService.listAll(facilityId));
        return ResponseEntity.ok(paginate(entries, page, size));
    }

    private <T> List<T> paginate(List<T> items, int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 100);
        int from = safePage * safeSize;
        if (from >= items.size()) return List.of();
        return items.subList(from, Math.min(from + safeSize, items.size()));
    }
}
