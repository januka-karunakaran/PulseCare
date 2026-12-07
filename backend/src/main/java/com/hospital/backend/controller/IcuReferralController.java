package com.hospital.backend.controller;

import com.hospital.backend.model.IcuReferral;
import com.hospital.backend.service.IcuReferralService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/icu/referrals")
@RequiredArgsConstructor
public class IcuReferralController {

    private final IcuReferralService referralService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<IcuReferral> create(
            @RequestParam String patientId,
            @RequestParam String encounterId,
            @RequestParam String sourceUnit,
            @RequestParam(required = false) String diagnosisRef,
            @RequestParam(required = false) String idempotencyKey,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(referralService.createReferral(patientId, encounterId, sourceUnit, diagnosisRef, idempotencyKey, actor));
    }

    @PostMapping("/{referralId}/accept")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<IcuReferral> accept(@PathVariable String referralId, Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.ok(referralService.acceptReferral(referralId, actor));
    }
}
