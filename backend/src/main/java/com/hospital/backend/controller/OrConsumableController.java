package com.hospital.backend.controller;

import com.hospital.backend.model.OrConsumableUsage;
import com.hospital.backend.service.OrConsumableService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/or/consumables")
@RequiredArgsConstructor
public class OrConsumableController {

    private final OrConsumableService consumableService;

    @PostMapping("/{caseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'PHARMACIST')")
    public ResponseEntity<OrConsumableUsage> recordUsage(
            @PathVariable String caseId,
            @RequestParam String itemCode,
            @RequestParam String batchLot,
            @RequestParam int quantity,
            @RequestParam String unit,
            @RequestParam BigDecimal unitCost,
            @RequestParam(required = false) LocalDate expiryDate,
            @RequestParam(defaultValue = "false") boolean quarantinedOrRecalled,
            @RequestParam String idempotencyKey,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(consumableService.recordUsage(caseId, itemCode, batchLot, quantity, unit,
                        unitCost, expiryDate, quarantinedOrRecalled, idempotencyKey, actor));
    }
}
