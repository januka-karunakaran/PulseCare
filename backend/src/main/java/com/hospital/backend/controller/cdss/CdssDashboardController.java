package com.hospital.backend.controller.cdss;

import com.hospital.backend.enums.cdss.CdssAlertStatus;
import com.hospital.backend.enums.cdss.CdssRiskLevel;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.ClinicalObservation;
import com.hospital.backend.model.cdss.CdssAlert;
import com.hospital.backend.model.cdss.ClinicalRiskAssessment;
import com.hospital.backend.repository.ClinicalObservationRepository;
import com.hospital.backend.repository.cdss.CdssAlertRepository;
import com.hospital.backend.repository.cdss.ClinicalRiskAssessmentRepository;
import com.hospital.backend.service.cdss.CdssAlertGenerationService;
import com.hospital.backend.service.cdss.CdssRiskAssessmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cdss/dashboard")
@RequiredArgsConstructor
public class CdssDashboardController {

    private final ClinicalObservationRepository observationRepository;
    private final CdssRiskAssessmentService riskAssessmentService;
    private final CdssAlertGenerationService alertGenerationService;
    private final ClinicalRiskAssessmentRepository riskRepository;
    private final CdssAlertRepository alertRepository;

    @PostMapping("/assess/{observationId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<ClinicalRiskAssessment> assessObservation(
            @PathVariable String observationId,
            Authentication auth) {
        ClinicalObservation obs = observationRepository.findById(observationId)
                .orElseThrow(() -> new ResourceNotFoundException("Observation not found: " + observationId));
        ClinicalRiskAssessment assessment = riskAssessmentService.assessAndRecord(obs, auth.getName());
        alertGenerationService.generateForAssessment(assessment);
        return ResponseEntity.ok(assessment);
    }

    @GetMapping("/assessments")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<Page<ClinicalRiskAssessment>> listAssessments(
            @RequestParam(required = false) CdssRiskLevel riskLevel,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageable = PageRequest.of(page, Math.min(size, 100));
        if (riskLevel != null) {
            return ResponseEntity.ok(riskRepository.findByRiskLevelOrderByAssessedAtDesc(riskLevel, pageable));
        }
        return ResponseEntity.ok(riskRepository.findAll(pageable));
    }

    @GetMapping("/assessments/patient/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<List<ClinicalRiskAssessment>> getPatientAssessments(@PathVariable String patientId) {
        return ResponseEntity.ok(riskAssessmentService.getPatientHistory(patientId));
    }

    @GetMapping("/alerts")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<Page<CdssAlert>> listAlerts(
            @RequestParam(required = false) CdssAlertStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageable = PageRequest.of(page, Math.min(size, 100));
        if (status != null) {
            return ResponseEntity.ok(alertRepository.findByStatusOrderByCreatedAtDesc(status, pageable));
        }
        return ResponseEntity.ok(alertRepository.findAll(pageable));
    }
}
