package com.hospital.backend.controller;

import com.hospital.backend.model.PacuHandoff;
import com.hospital.backend.service.PacuHandoffService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/or/pacu-handoffs")
@RequiredArgsConstructor
public class PacuHandoffController {

    private final PacuHandoffService handoffService;

    @PostMapping("/{caseId}/initiate")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<PacuHandoff> initiate(
            @PathVariable String caseId,
            @RequestParam String patientId,
            @RequestParam String sbarSummary,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(handoffService.initiateHandoff(caseId, patientId, sbarSummary, actor));
    }

    @PostMapping("/{caseId}/acknowledge")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<PacuHandoff> acknowledge(
            @PathVariable String caseId,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.ok(handoffService.acknowledgeHandoff(caseId, actor));
    }
}
