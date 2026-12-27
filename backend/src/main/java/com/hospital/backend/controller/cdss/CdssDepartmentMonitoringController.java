package com.hospital.backend.controller.cdss;

import com.hospital.backend.enums.cdss.CdssAlertStatus;
import com.hospital.backend.model.cdss.CdssAlert;
import com.hospital.backend.model.cdss.ClinicalRiskAssessment;
import com.hospital.backend.repository.cdss.CdssAlertRepository;
import com.hospital.backend.repository.cdss.ClinicalRiskAssessmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cdss/departments")
@RequiredArgsConstructor
public class CdssDepartmentMonitoringController {

    private final CdssAlertRepository alertRepository;
    private final ClinicalRiskAssessmentRepository riskRepository;

    @GetMapping("/{department}/alerts")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<Page<CdssAlert>> departmentAlerts(
            @PathVariable String department,
            @RequestParam(defaultValue = "OPEN") CdssAlertStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(alertRepository.findByDepartmentAndStatusOrderByCreatedAtDesc(
                department, status, PageRequest.of(page, Math.min(size, 100))));
    }

    @GetMapping("/{department}/assessments")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<Page<ClinicalRiskAssessment>> departmentAssessments(
            @PathVariable String department,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(riskRepository.findByDepartmentOrderByAssessedAtDesc(
                department, PageRequest.of(page, Math.min(size, 100))));
    }

    @GetMapping("/{department}/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<Map<String, Object>> departmentSummary(@PathVariable String department) {
        long openAlerts = alertRepository.findByDepartmentAndStatusOrderByCreatedAtDesc(
                department, CdssAlertStatus.OPEN, PageRequest.of(0, 1)).getTotalElements();
        long escalatedAlerts = alertRepository.findByDepartmentAndStatusOrderByCreatedAtDesc(
                department, CdssAlertStatus.ESCALATED, PageRequest.of(0, 1)).getTotalElements();
        long totalAssessments = riskRepository.findByDepartmentOrderByAssessedAtDesc(
                department, PageRequest.of(0, 1)).getTotalElements();
        return ResponseEntity.ok(Map.of(
                "department", department,
                "openAlerts", openAlerts,
                "escalatedAlerts", escalatedAlerts,
                "totalAssessments", totalAssessments
        ));
    }
}
