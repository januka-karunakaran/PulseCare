package com.hospital.backend.controller;

import com.hospital.backend.model.IcuConsumableUsage;
import com.hospital.backend.service.IcuConsumableService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/icu/consumables")
@RequiredArgsConstructor
public class IcuConsumableController {

    private final IcuConsumableService consumableService;

    @PostMapping("/{encounterId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'PHARMACIST')")
    public ResponseEntity<IcuConsumableUsage> record(
            @PathVariable String encounterId,
            @RequestParam String itemCode,
            @RequestParam String batchLot,
            @RequestParam int quantity,
            @RequestParam(required = false) LocalDate expiryDate,
            @RequestParam(defaultValue = "false") boolean recalled,
            @RequestParam String idempotencyKey,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(consumableService.recordUsage(encounterId, itemCode, batchLot, quantity, expiryDate, recalled, idempotencyKey, actor));
    }
}
