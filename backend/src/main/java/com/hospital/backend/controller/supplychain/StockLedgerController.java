package com.hospital.backend.controller.supplychain;

import com.hospital.backend.model.supplychain.StockLedgerEntry;
import com.hospital.backend.service.supplychain.StockLedgerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supply-chain/ledger")
@RequiredArgsConstructor
public class StockLedgerController {

    private final StockLedgerService ledgerService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<List<StockLedgerEntry>> listAll(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId) {
        return ResponseEntity.ok(ledgerService.listAll(facilityId));
    }

    @GetMapping("/location/{locationId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<List<StockLedgerEntry>> listByLocation(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String locationId) {
        return ResponseEntity.ok(ledgerService.listByLocation(facilityId, locationId));
    }

    @GetMapping("/item/{itemId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<List<StockLedgerEntry>> listByItem(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String itemId) {
        return ResponseEntity.ok(ledgerService.listByItem(facilityId, itemId));
    }
}
