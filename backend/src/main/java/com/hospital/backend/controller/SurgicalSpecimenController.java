package com.hospital.backend.controller;

import com.hospital.backend.model.SurgicalSpecimenCustody;
import com.hospital.backend.service.SurgicalSpecimenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/or/specimens")
@RequiredArgsConstructor
public class SurgicalSpecimenController {

    private final SurgicalSpecimenService specimenService;

    @PostMapping("/collect")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<SurgicalSpecimenCustody> collect(
            @RequestParam String caseId,
            @RequestParam String patientId,
            @RequestParam String containerLabelId,
            @RequestParam String specimenType,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(specimenService.collectSpecimen(caseId, patientId, containerLabelId, specimenType, actor));
    }

    @PostMapping("/{containerLabelId}/receive")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECHNICIAN', 'STAFF')")
    public ResponseEntity<SurgicalSpecimenCustody> receive(
            @PathVariable String containerLabelId,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.ok(specimenService.acknowledgeLabReceipt(containerLabelId, actor));
    }
}
