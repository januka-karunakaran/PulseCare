package com.hospital.backend.controller;

import com.hospital.backend.model.TriageAssessment;
import com.hospital.backend.service.TriageAssessmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ed/triage")
@RequiredArgsConstructor
public class TriageAssessmentController {

    private final TriageAssessmentService triageService;

    @PostMapping("/{visitId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<TriageAssessment> assignTriage(
            @PathVariable String visitId,
            @RequestParam String policyVersion,
            @RequestParam String assignedCategory,
            @RequestParam String chiefComplaint,
            @RequestParam(required = false) String notes,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(triageService.assignTriage(visitId, policyVersion, assignedCategory, chiefComplaint, notes, actor));
    }
}
