package com.hospital.backend.controller;

import com.hospital.backend.model.EdArrivalRegistration;
import com.hospital.backend.service.EdArrivalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ed/arrivals")
@RequiredArgsConstructor
public class EdArrivalController {

    private final EdArrivalService arrivalService;

    @PostMapping("/{visitId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'STAFF')")
    public ResponseEntity<EdArrivalRegistration> register(
            @PathVariable String visitId,
            @RequestParam String arrivalMode,
            @RequestParam(defaultValue = "false") boolean unidentified,
            @RequestParam(required = false) String idempotencyKey,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(arrivalService.registerArrival(visitId, arrivalMode, unidentified, idempotencyKey, actor));
    }

    @PostMapping("/{visitId}/reconcile")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<EdArrivalRegistration> reconcile(
            @PathVariable String visitId,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.ok(arrivalService.reconcileIdentity(visitId, actor));
    }
}
