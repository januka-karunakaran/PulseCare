package com.hospital.backend.controller;

import com.hospital.backend.model.IcuShiftHandoff;
import com.hospital.backend.service.IcuShiftHandoffService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/icu/handoffs")
@RequiredArgsConstructor
public class IcuShiftHandoffController {

    private final IcuShiftHandoffService handoffService;

    @PostMapping("/{encounterId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<IcuShiftHandoff> create(
            @PathVariable String encounterId,
            @RequestBody String sbarSummary,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED).body(handoffService.createHandoff(encounterId, sbarSummary, actor));
    }

    @PostMapping("/{handoffId}/acknowledge")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<IcuShiftHandoff> acknowledge(@PathVariable String handoffId, Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.ok(handoffService.acknowledgeHandoff(handoffId, actor));
    }
}
