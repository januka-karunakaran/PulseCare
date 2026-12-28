package com.hospital.backend.controller.interop;

import com.hospital.backend.model.interop.InteropConsentDecision;
import com.hospital.backend.service.interop.InteropConsentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interop/consent")
@RequiredArgsConstructor
public class InteropConsentController {

    private final InteropConsentService consentService;

    @PostMapping("/evaluate")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<InteropConsentDecision> evaluate(
            @RequestParam String patientId,
            @RequestParam(defaultValue = "SHARING") String purpose,
            @RequestParam(required = false) String targetOrganizationId
    ) {
        return ResponseEntity.ok(consentService.evaluateAndRecord(patientId, purpose, targetOrganizationId));
    }

    @GetMapping("/patients/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<List<InteropConsentDecision>> getForPatient(@PathVariable String patientId) {
        return ResponseEntity.ok(consentService.getDecisionsForPatient(patientId));
    }

    @GetMapping("/recent")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<List<InteropConsentDecision>> getRecent() {
        return ResponseEntity.ok(consentService.getRecentDecisions());
    }
}
