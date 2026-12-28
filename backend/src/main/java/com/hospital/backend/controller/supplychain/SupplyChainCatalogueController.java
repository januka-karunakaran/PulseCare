package com.hospital.backend.controller.supplychain;

import com.hospital.backend.enums.supplychain.InventoryClassification;
import com.hospital.backend.enums.supplychain.InventoryItemStatus;
import com.hospital.backend.model.supplychain.SupplyChainItem;
import com.hospital.backend.service.supplychain.SupplyChainCatalogueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supply-chain/items")
@RequiredArgsConstructor
public class SupplyChainCatalogueController {

    private final SupplyChainCatalogueService catalogueService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH', 'DOCTOR')")
    public ResponseEntity<List<SupplyChainItem>> listItems(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam(required = false) InventoryClassification classification,
            @RequestParam(required = false) InventoryItemStatus status,
            @RequestParam(required = false) String query) {
        return ResponseEntity.ok(catalogueService.listItems(facilityId, classification, status, query));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH', 'DOCTOR')")
    public ResponseEntity<SupplyChainItem> getItem(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String id) {
        return ResponseEntity.ok(catalogueService.getById(facilityId, id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<SupplyChainItem> createItem(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestBody SupplyChainItem request) {
        return ResponseEntity.ok(catalogueService.createItem(facilityId, request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<SupplyChainItem> updateItem(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String id,
            @RequestBody SupplyChainItem request) {
        return ResponseEntity.ok(catalogueService.updateItem(facilityId, id, request));
    }
}
