package com.hospital.backend.controller.medsafety;

import com.hospital.backend.model.ClinicalAuditLog;
import com.hospital.backend.service.medsafety.MedSafetyAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/medication-safety/audit")
@RequiredArgsConstructor
public class MedSafetyAuditController {

    private final MedSafetyAuditService auditService;

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PHARMACIST')")
    public ResponseEntity<List<ClinicalAuditLog>> patientAudit(@PathVariable String patientId) {
        return ResponseEntity.ok(auditService.getPatientAuditHistory(patientId));
    }
}
