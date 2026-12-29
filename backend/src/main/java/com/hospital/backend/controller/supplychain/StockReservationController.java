package com.hospital.backend.controller.supplychain;

import com.hospital.backend.model.supplychain.StockReservation;
import com.hospital.backend.service.supplychain.StockReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/supply-chain/reservations")
@RequiredArgsConstructor
public class StockReservationController {

    private final StockReservationService reservationService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<StockReservation> reserve(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam String itemId,
            @RequestParam(required = false) String sku,
            @RequestParam String locationId,
            @RequestParam(required = false) String batchId,
            @RequestParam BigDecimal quantity,
            @RequestParam(defaultValue = "ORDER") String referenceType,
            @RequestParam String referenceId,
            @RequestParam(required = false) String idempotencyKey,
            @RequestParam(required = false) Integer ttlMinutes,
            Authentication auth) {
        String actor = auth != null ? auth.getName() : "SYSTEM";
        String role = auth != null && !auth.getAuthorities().isEmpty()
                ? auth.getAuthorities().iterator().next().getAuthority()
                : "ROLE_ADMIN";
        return ResponseEntity.ok(reservationService.reserveStock(
                facilityId, itemId, sku, locationId, batchId, quantity,
                referenceType, referenceId, idempotencyKey, actor, role, ttlMinutes));
    }

    @PostMapping("/{id}/release")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<StockReservation> release(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String id,
            @RequestParam(required = false) String reason,
            Authentication auth) {
        String actor = auth != null ? auth.getName() : "SYSTEM";
        return ResponseEntity.ok(reservationService.releaseReservation(facilityId, id, actor, "STAFF", reason));
    }

    @PostMapping("/expire-stale")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> expireStale(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId) {
        int count = reservationService.expireStaleReservations(facilityId, Instant.now());
        return ResponseEntity.ok(Map.of("expiredCount", count));
    }
}
