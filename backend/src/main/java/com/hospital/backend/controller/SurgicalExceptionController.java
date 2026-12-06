package com.hospital.backend.controller;

import com.hospital.backend.model.SurgicalExceptionEvent;
import com.hospital.backend.service.SurgicalExceptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/or/exceptions")
@RequiredArgsConstructor
public class SurgicalExceptionController {

    private final SurgicalExceptionService exceptionService;

    @PostMapping("/{caseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<SurgicalExceptionEvent> recordException(
            @PathVariable String caseId,
            @RequestParam String exceptionType,
            @RequestParam String policyReference,
            @RequestParam String reason,
            @RequestParam(required = false) String idempotencyKey,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(exceptionService.recordException(caseId, exceptionType, policyReference, reason, idempotencyKey, actor));
    }
}
