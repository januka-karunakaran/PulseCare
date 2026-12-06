package com.hospital.backend.controller;

import com.hospital.backend.dto.or.CreateSurgicalCaseRequest;
import com.hospital.backend.enums.SurgicalCaseStatus;
import com.hospital.backend.model.SurgicalCase;
import com.hospital.backend.service.SurgicalCaseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/or/cases")
@RequiredArgsConstructor
public class SurgicalCaseController {

    private final SurgicalCaseService surgicalCaseService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<SurgicalCase> createCase(
            @Valid @RequestBody CreateSurgicalCaseRequest request,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED).body(surgicalCaseService.createCase(request, actor));
    }

    @PatchMapping("/{caseId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<SurgicalCase> transitionStatus(
            @PathVariable String caseId,
            @RequestParam SurgicalCaseStatus status,
            @RequestParam(required = false) String reason,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.ok(surgicalCaseService.transitionStatus(caseId, status, reason, actor));
    }

    @GetMapping("/{caseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'PATIENT')")
    public ResponseEntity<SurgicalCase> getCase(@PathVariable String caseId, Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "";
        boolean isStaffOrAdmin = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> !a.getAuthority().equals("ROLE_PATIENT"));
        return ResponseEntity.ok(surgicalCaseService.getCaseForActor(caseId, actor, isStaffOrAdmin));
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<Page<SurgicalCase>> listByPatient(
            @PathVariable String patientId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(surgicalCaseService.listByPatient(patientId, PageRequest.of(page, Math.min(size, 100))));
    }
}
