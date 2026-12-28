package com.hospital.backend.controller.supplychain;

import com.hospital.backend.enums.SupplierStatus;
import com.hospital.backend.model.supplychain.SupplyChainSupplier;
import com.hospital.backend.service.supplychain.SupplyChainSupplierService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supply-chain/suppliers")
@RequiredArgsConstructor
public class SupplyChainSupplierController {

    private final SupplyChainSupplierService supplierService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<SupplyChainSupplier>> list(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam(required = false) SupplierStatus status) {
        return ResponseEntity.ok(supplierService.listSuppliers(facilityId, status));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<SupplyChainSupplier> get(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String id) {
        return ResponseEntity.ok(supplierService.getSupplier(facilityId, id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SupplyChainSupplier> create(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestBody SupplyChainSupplier req) {
        return ResponseEntity.ok(supplierService.createSupplier(facilityId, req));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SupplyChainSupplier> updateStatus(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String id,
            @RequestParam SupplierStatus status) {
        return ResponseEntity.ok(supplierService.updateStatus(facilityId, id, status));
    }
}
