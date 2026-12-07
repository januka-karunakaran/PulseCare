package com.hospital.backend.controller;

import com.hospital.backend.model.IcuChargeRecord;
import com.hospital.backend.service.IcuBillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/icu/billing")
@RequiredArgsConstructor
public class IcuBillingController {

    private final IcuBillingService billingService;

    @PostMapping("/{encounterId}/charges")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    public ResponseEntity<IcuChargeRecord> captureCharge(
            @PathVariable String encounterId,
            @RequestParam String patientId,
            @RequestParam String sourceEventKey,
            @RequestParam String tariffCode,
            @RequestParam BigDecimal amount,
            @RequestParam(defaultValue = "LKR") String currency,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(billingService.captureCharge(encounterId, patientId, sourceEventKey, tariffCode, amount, currency, actor));
    }
}
