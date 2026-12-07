package com.hospital.backend.controller;

import com.hospital.backend.model.IcuLineDrainEvent;
import com.hospital.backend.service.IcuLineDrainService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/icu/lines-drains")
@RequiredArgsConstructor
public class IcuLineDrainController {

    private final IcuLineDrainService lineDrainService;

    @PostMapping("/{encounterId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<IcuLineDrainEvent> record(
            @PathVariable String encounterId,
            @RequestParam String deviceType,
            @RequestParam String siteStatus,
            @RequestParam String status,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(lineDrainService.recordEvent(encounterId, deviceType, siteStatus, status, actor));
    }
}
