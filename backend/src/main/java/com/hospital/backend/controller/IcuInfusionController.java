package com.hospital.backend.controller;

import com.hospital.backend.model.IcuInfusionRecord;
import com.hospital.backend.service.IcuInfusionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/icu/infusions")
@RequiredArgsConstructor
public class IcuInfusionController {

    private final IcuInfusionService infusionService;

    @PostMapping("/{encounterId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<IcuInfusionRecord> record(
            @PathVariable String encounterId,
            @RequestParam String orderId,
            @RequestParam String status,
            @RequestParam String idempotencyKey,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(infusionService.recordInfusion(encounterId, orderId, status, idempotencyKey, actor));
    }
}
