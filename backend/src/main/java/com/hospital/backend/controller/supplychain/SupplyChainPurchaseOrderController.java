package com.hospital.backend.controller.supplychain;

import com.hospital.backend.enums.PurchaseOrderStatus;
import com.hospital.backend.model.supplychain.SupplyChainPurchaseOrder;
import com.hospital.backend.service.supplychain.SupplyChainPurchaseOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supply-chain/purchase-orders")
@RequiredArgsConstructor
public class SupplyChainPurchaseOrderController {

    private final SupplyChainPurchaseOrderService poService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<SupplyChainPurchaseOrder>> list(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam(required = false) PurchaseOrderStatus status) {
        return ResponseEntity.ok(poService.list(facilityId, status));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<SupplyChainPurchaseOrder> get(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String id) {
        return ResponseEntity.ok(poService.getById(facilityId, id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<SupplyChainPurchaseOrder> create(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestBody SupplyChainPurchaseOrder req,
            Authentication auth) {
        String actor = auth != null ? auth.getName() : "SYSTEM";
        return ResponseEntity.ok(poService.createPurchaseOrder(facilityId, req, actor));
    }
}
