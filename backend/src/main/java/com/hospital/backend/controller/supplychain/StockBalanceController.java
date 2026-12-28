package com.hospital.backend.controller.supplychain;

import com.hospital.backend.model.supplychain.StockBalance;
import com.hospital.backend.service.supplychain.StockBalanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/supply-chain/balances")
@RequiredArgsConstructor
public class StockBalanceController {

    private final StockBalanceService balanceService;

    @GetMapping("/location/{locationId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH', 'DOCTOR')")
    public ResponseEntity<List<StockBalance>> listByLocation(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String locationId) {
        return ResponseEntity.ok(balanceService.listByLocation(facilityId, locationId));
    }

    @GetMapping("/item/{itemId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH', 'DOCTOR')")
    public ResponseEntity<List<StockBalance>> listByItem(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String itemId) {
        return ResponseEntity.ok(balanceService.listByItem(facilityId, itemId));
    }

    @GetMapping("/low-stock")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<List<StockBalance>> listLowStock(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId) {
        return ResponseEntity.ok(balanceService.listLowStock(facilityId));
    }

    @PatchMapping("/reorder-level")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<StockBalance> updateReorderLevel(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam String itemId,
            @RequestParam String locationId,
            @RequestParam BigDecimal reorderLevel) {
        return ResponseEntity.ok(balanceService.updateReorderLevel(facilityId, itemId, locationId, reorderLevel));
    }
}
