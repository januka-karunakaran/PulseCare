package com.hospital.backend.controller.supplychain;

import com.hospital.backend.model.supplychain.SupplierCatalogPrice;
import com.hospital.backend.service.supplychain.SupplierCatalogPriceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supply-chain/supplier-catalog")
@RequiredArgsConstructor
public class SupplierCatalogPriceController {

    private final SupplierCatalogPriceService catalogPriceService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<SupplierCatalogPrice> publishPrice(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestBody SupplierCatalogPrice req) {
        return ResponseEntity.ok(catalogPriceService.publishQuotedPrice(facilityId, req));
    }

    @GetMapping("/history")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<SupplierCatalogPrice>> history(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam String supplierId,
            @RequestParam String itemId) {
        return ResponseEntity.ok(catalogPriceService.getPriceHistory(facilityId, supplierId, itemId));
    }

    @GetMapping("/item/{itemId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<SupplierCatalogPrice>> quotesForItem(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String itemId) {
        return ResponseEntity.ok(catalogPriceService.listActiveQuotesForItem(facilityId, itemId));
    }
}
