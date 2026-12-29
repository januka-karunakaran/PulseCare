package com.hospital.backend.controller.supplychain;

import com.hospital.backend.model.supplychain.InventoryValuationSnapshot;
import com.hospital.backend.service.supplychain.InventoryValuationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supply-chain/valuation")
@RequiredArgsConstructor
public class InventoryValuationController {

    private final InventoryValuationService valuationService;

    @GetMapping("/snapshots")
    @PreAuthorize("hasAnyRole('ADMIN', 'BILLING_STAFF', 'PHARMACIST')")
    public ResponseEntity<List<InventoryValuationSnapshot>> listSnapshots(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam(required = false) String locationId) {
        return ResponseEntity.ok(valuationService.listHistory(facilityId, locationId));
    }

    @PostMapping("/snapshots")
    @PreAuthorize("hasAnyRole('ADMIN', 'BILLING_STAFF')")
    public ResponseEntity<InventoryValuationSnapshot> captureSnapshot(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam(required = false) String locationId,
            Authentication auth) {
        String actor = auth != null ? auth.getName() : "SYSTEM";
        return ResponseEntity.ok(valuationService.captureLocationValuationSnapshot(facilityId, locationId, actor));
    }
}
