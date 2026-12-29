package com.hospital.backend.controller.supplychain;

import com.hospital.backend.model.supplychain.SupplyChainBatch;
import com.hospital.backend.service.supplychain.FefoAllocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/supply-chain/expiry")
@RequiredArgsConstructor
public class FefoExpiryController {

    private final FefoAllocationService fefoService;

    @GetMapping("/fefo-suggest")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<FefoAllocationService.FefoSuggestionResult> suggestFefo(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam String itemId,
            @RequestParam String locationId,
            @RequestParam BigDecimal quantity) {
        return ResponseEntity.ok(fefoService.suggestFefoAllocations(facilityId, itemId, locationId, quantity, LocalDate.now()));
    }

    @GetMapping("/expired")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<List<SupplyChainBatch>> listExpired(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId) {
        return ResponseEntity.ok(fefoService.listExpiredBatches(facilityId, LocalDate.now()));
    }

    @GetMapping("/near-expiry")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<List<SupplyChainBatch>> listNearExpiry(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam(defaultValue = "60") int warningDays) {
        return ResponseEntity.ok(fefoService.listNearExpiryBatches(facilityId, warningDays, LocalDate.now()));
    }
}
