package com.hospital.backend.controller;

import com.hospital.backend.model.IcuRapidResponseEvent;
import com.hospital.backend.service.IcuRapidResponseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/icu/rapid-response")
@RequiredArgsConstructor
public class IcuRapidResponseController {

    private final IcuRapidResponseService rapidResponseService;

    @PostMapping("/{encounterId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<IcuRapidResponseEvent> initiate(
            @PathVariable String encounterId,
            @RequestParam String reason,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED).body(rapidResponseService.initiate(encounterId, reason, actor));
    }

    @PostMapping("/{eventId}/acknowledge")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<IcuRapidResponseEvent> acknowledge(@PathVariable String eventId, Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.ok(rapidResponseService.acknowledge(eventId, actor));
    }
}
