package com.hospital.backend.controller;

import com.hospital.backend.model.EdMarRecord;
import com.hospital.backend.service.EdMarService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ed/mar")
@RequiredArgsConstructor
public class EdMarController {

    private final EdMarService marService;

    @PostMapping("/{visitId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<EdMarRecord> record(
            @PathVariable String visitId,
            @RequestParam String orderId,
            @RequestParam String patientId,
            @RequestParam String outcome,
            @RequestParam String idempotencyKey,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(marService.recordAdministration(visitId, orderId, patientId, outcome, idempotencyKey, actor));
    }
}
