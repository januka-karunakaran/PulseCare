package com.hospital.backend.controller.cdss;

import com.hospital.backend.model.ClinicalAuditLog;
import com.hospital.backend.service.cdss.CdssAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cdss/audit")
@RequiredArgsConstructor
public class CdssAuditController {

    private final CdssAuditService cdssAuditService;

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<List<ClinicalAuditLog>> getPatientAudit(@PathVariable String patientId) {
        return ResponseEntity.ok(cdssAuditService.getPatientCdssAudit(patientId));
    }
}
