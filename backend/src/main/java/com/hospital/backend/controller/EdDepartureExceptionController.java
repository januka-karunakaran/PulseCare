package com.hospital.backend.controller;

import com.hospital.backend.model.EdDepartureException;
import com.hospital.backend.service.EdDepartureExceptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ed/departure-exceptions")
@RequiredArgsConstructor
public class EdDepartureExceptionController {

    private final EdDepartureExceptionService exceptionService;

    @PostMapping("/{visitId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<EdDepartureException> record(
            @PathVariable String visitId,
            @RequestParam String exceptionType,
            @RequestParam String reason,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(exceptionService.recordException(visitId, exceptionType, reason, actor));
    }
}
