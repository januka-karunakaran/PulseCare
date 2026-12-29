package com.hospital.backend.controller.supplychain;

import com.hospital.backend.model.supplychain.QuarantineRecord;
import com.hospital.backend.service.supplychain.QuarantineService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supply-chain/quarantine")
@RequiredArgsConstructor
public class QuarantineController {

    private final QuarantineService quarantineService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<List<QuarantineRecord>> list(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(quarantineService.list(facilityId, status));
    }

    @PostMapping("/batch/{batchId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<QuarantineRecord> quarantine(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String batchId,
            @RequestParam String reasonType,
            @RequestParam(required = false) String reasonNotes,
            Authentication auth) {
        String actor = auth != null ? auth.getName() : "SYSTEM";
        return ResponseEntity.ok(quarantineService.quarantineBatch(facilityId, batchId, reasonType, reasonNotes, actor));
    }

    @PostMapping("/{id}/release")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<QuarantineRecord> release(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String id,
            Authentication auth) {
        String actor = auth != null ? auth.getName() : "SYSTEM";
        return ResponseEntity.ok(quarantineService.releaseQuarantine(facilityId, id, actor));
    }

    @PostMapping("/{id}/dispose")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<QuarantineRecord> dispose(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String id,
            Authentication auth) {
        String actor = auth != null ? auth.getName() : "SYSTEM";
        return ResponseEntity.ok(quarantineService.disposeQuarantined(facilityId, id, actor));
    }
}
