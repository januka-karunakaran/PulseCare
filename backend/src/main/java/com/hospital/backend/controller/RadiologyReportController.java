package com.hospital.backend.controller;

import com.hospital.backend.model.RadiologyReport;
import com.hospital.backend.service.RadiologyReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/radiology/reports")
@RequiredArgsConstructor
public class RadiologyReportController {

    private final RadiologyReportService reportService;

    @PostMapping("/draft")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<RadiologyReport> saveDraft(
            @RequestParam String orderId,
            @RequestParam String studyInstanceUid,
            @RequestParam String patientId,
            @RequestParam String findings,
            @RequestParam String impression) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reportService.saveDraft(orderId, studyInstanceUid, patientId, findings, impression));
    }

    @PostMapping("/{reportId}/sign")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<RadiologyReport> signFinal(@PathVariable String reportId, Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.ok(reportService.signFinal(reportId, actor));
    }

    @PostMapping("/{reportId}/amend")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<RadiologyReport> amend(
            @PathVariable String reportId,
            @RequestParam String findings,
            @RequestParam String impression,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reportService.amendReport(reportId, findings, impression, actor));
    }
}
