package com.hospital.backend.controller.supplychain;

import com.hospital.backend.model.supplychain.StockCountSession;
import com.hospital.backend.service.supplychain.StockCountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/supply-chain/stock-counts")
@RequiredArgsConstructor
public class StockCountController {

    private final StockCountService countService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<List<StockCountSession>> list(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId) {
        return ResponseEntity.ok(countService.list(facilityId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<StockCountSession> start(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam String locationId,
            @RequestParam(defaultValue = "true") boolean blindCount,
            @RequestBody(required = false) List<String> itemIds,
            Authentication auth) {
        String actor = auth != null ? auth.getName() : "SYSTEM";
        return ResponseEntity.ok(countService.startSession(facilityId, locationId, blindCount, itemIds, actor));
    }

    @GetMapping("/{id}/counter-view")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<StockCountSession> getCounterView(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String id) {
        return ResponseEntity.ok(countService.getForCounter(facilityId, id));
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<StockCountSession> submit(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String id,
            @RequestBody Map<String, BigDecimal> physicalCounts) {
        return ResponseEntity.ok(countService.submitCounts(facilityId, id, physicalCounts));
    }

    @PostMapping("/{id}/reconcile")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StockCountSession> reconcile(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String id,
            Authentication auth) {
        String actor = auth != null ? auth.getName() : "SYSTEM";
        return ResponseEntity.ok(countService.reconcileSession(facilityId, id, actor));
    }
}
