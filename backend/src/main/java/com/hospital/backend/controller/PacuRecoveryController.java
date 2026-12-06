package com.hospital.backend.controller;

import com.hospital.backend.model.PacuRecoveryRecord;
import com.hospital.backend.service.PacuRecoveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/or/pacu-recovery")
@RequiredArgsConstructor
public class PacuRecoveryController {

    private final PacuRecoveryService recoveryService;

    @PostMapping("/{caseId}/admit")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<PacuRecoveryRecord> admit(
            @PathVariable String caseId,
            @RequestParam String patientId,
            @RequestParam String pacuBedId,
            @RequestParam(defaultValue = "false") boolean outpatient) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(recoveryService.admitToPacu(caseId, patientId, pacuBedId, outpatient));
    }

    @PostMapping("/{caseId}/clear")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<PacuRecoveryRecord> clear(
            @PathVariable String caseId,
            @RequestParam(required = false) String destinationBedId,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.ok(recoveryService.signClinicalClearance(caseId, destinationBedId, actor));
    }
}
