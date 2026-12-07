package com.hospital.backend.controller;

import com.hospital.backend.model.RadiologyChargeRecord;
import com.hospital.backend.service.RadiologyBillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/radiology/billing")
@RequiredArgsConstructor
public class RadiologyBillingController {

    private final RadiologyBillingService billingService;

    @PostMapping("/{orderId}/charges")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    public ResponseEntity<RadiologyChargeRecord> captureCharge(
            @PathVariable String orderId,
            @RequestParam String patientId,
            @RequestParam String sourceEventKey,
            @RequestParam String billingCode,
            @RequestParam BigDecimal amount,
            @RequestParam(defaultValue = "LKR") String currency,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(billingService.captureCharge(orderId, patientId, sourceEventKey, billingCode, amount, currency, actor));
    }
}
