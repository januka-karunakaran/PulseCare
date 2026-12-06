package com.hospital.backend.controller;

import com.hospital.backend.model.EdChargeRecord;
import com.hospital.backend.service.EdBillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/ed/billing")
@RequiredArgsConstructor
public class EdBillingController {

    private final EdBillingService billingService;

    @PostMapping("/{visitId}/charges")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    public ResponseEntity<EdChargeRecord> captureCharge(
            @PathVariable String visitId,
            @RequestParam String patientId,
            @RequestParam String sourceEventKey,
            @RequestParam String tariffCode,
            @RequestParam BigDecimal amount,
            @RequestParam(defaultValue = "LKR") String currency,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(billingService.captureCharge(visitId, patientId, sourceEventKey, tariffCode, amount, currency, actor));
    }
}
