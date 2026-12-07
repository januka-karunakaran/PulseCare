package com.hospital.backend.controller;

import com.hospital.backend.model.EdCriticalResultAck;
import com.hospital.backend.service.EdCriticalResultAckService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ed/results")
@RequiredArgsConstructor
public class EdCriticalResultAckController {

    private final EdCriticalResultAckService ackService;

    @PostMapping("/{visitId}/{resultId}/acknowledge")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<EdCriticalResultAck> acknowledge(
            @PathVariable String visitId,
            @PathVariable String resultId,
            @RequestParam(defaultValue = "v1") String policyVersion,
            @RequestParam(required = false) String escalationReason,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ackService.acknowledge(visitId, resultId, policyVersion, escalationReason, actor));
    }
}
