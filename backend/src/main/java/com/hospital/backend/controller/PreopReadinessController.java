package com.hospital.backend.controller;

import com.hospital.backend.model.PreopReadinessRecord;
import com.hospital.backend.service.PreopReadinessService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/or/preop")
@RequiredArgsConstructor
public class PreopReadinessController {

    private final PreopReadinessService preopReadinessService;

    @PostMapping("/{caseId}/consent")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<PreopReadinessRecord> recordConsent(
            @PathVariable String caseId,
            @RequestParam String patientId,
            @RequestParam String docRef,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.ok(preopReadinessService.recordConsentReference(caseId, patientId, docRef, actor));
    }

    @PostMapping("/{caseId}/consent/withdraw")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<PreopReadinessRecord> withdrawConsent(
            @PathVariable String caseId,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.ok(preopReadinessService.withdrawConsent(caseId, actor));
    }

    @PostMapping("/{caseId}/anesthesia-assessment")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<PreopReadinessRecord> recordAnesthesiaAssessment(
            @PathVariable String caseId,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.ok(preopReadinessService.recordAnesthesiaAssessment(caseId, actor));
    }
}
