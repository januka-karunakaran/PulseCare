package com.hospital.backend.controller.supplychain;

import com.hospital.backend.model.PharmacyStockMovement;
import com.hospital.backend.service.supplychain.PharmacySupplyChainBridgeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supply-chain/pharmacy-integration")
@RequiredArgsConstructor
public class PharmacySupplyChainBridgeController {

    private final PharmacySupplyChainBridgeService bridgeService;

    @GetMapping("/items/{supplyChainItemId}/stock")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<PharmacySupplyChainBridgeService.PharmacyStockSummary> getStock(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String supplyChainItemId) {
        return ResponseEntity.ok(bridgeService.getAuthoritativePharmacyStock(facilityId, supplyChainItemId));
    }

    @GetMapping("/items/{supplyChainItemId}/movements")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<PharmacyStockMovement>> getMovements(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String supplyChainItemId) {
        return ResponseEntity.ok(bridgeService.getPharmacyMovementHistory(facilityId, supplyChainItemId));
    }
}
