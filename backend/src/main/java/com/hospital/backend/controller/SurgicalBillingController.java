package com.hospital.backend.controller;

import com.hospital.backend.model.SurgicalChargeRecord;
import com.hospital.backend.service.SurgicalBillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/or/billing")
@RequiredArgsConstructor
public class SurgicalBillingController {

    private final SurgicalBillingService billingService;

    @PostMapping("/{caseId}/charges")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    public ResponseEntity<SurgicalChargeRecord> captureCharge(
            @PathVariable String caseId,
            @RequestParam String patientId,
            @RequestParam String sourceEventKey,
            @RequestParam String tariffCode,
            @RequestParam BigDecimal amount,
            @RequestParam(defaultValue = "LKR") String currency,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(billingService.captureCharge(caseId, patientId, sourceEventKey, tariffCode, amount, currency, actor));
    }

    @GetMapping("/{caseId}/charges")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE', 'DOCTOR')")
    public ResponseEntity<List<SurgicalChargeRecord>> getCaseCharges(@PathVariable String caseId) {
        return ResponseEntity.ok(billingService.getCaseCharges(caseId));
    }
}
