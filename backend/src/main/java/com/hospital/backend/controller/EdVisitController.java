package com.hospital.backend.controller;

import com.hospital.backend.enums.EdVisitStatus;
import com.hospital.backend.model.EdVisit;
import com.hospital.backend.service.EdVisitService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ed/visits")
@RequiredArgsConstructor
public class EdVisitController {

    private final EdVisitService edVisitService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'STAFF')")
    public ResponseEntity<EdVisit> createVisit(
            @RequestParam String siteId,
            @RequestParam String patientId,
            @RequestParam(required = false) String encounterId,
            @RequestParam String arrivalSource,
            @RequestParam(required = false) String idempotencyKey) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(edVisitService.createVisit(siteId, patientId, encounterId, arrivalSource, idempotencyKey));
    }

    @PatchMapping("/{visitId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<EdVisit> transitionStatus(
            @PathVariable String visitId,
            @RequestParam EdVisitStatus status) {
        return ResponseEntity.ok(edVisitService.transitionStatus(visitId, status));
    }

    @GetMapping("/{visitId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'PATIENT')")
    public ResponseEntity<EdVisit> getVisit(@PathVariable String visitId, Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "";
        boolean isStaffOrAdmin = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> !a.getAuthority().equals("ROLE_PATIENT"));
        return ResponseEntity.ok(edVisitService.getVisitForActor(visitId, actor, isStaffOrAdmin));
    }
}
