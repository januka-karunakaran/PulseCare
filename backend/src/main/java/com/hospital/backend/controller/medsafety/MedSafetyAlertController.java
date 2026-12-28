package com.hospital.backend.controller.medsafety;

import com.hospital.backend.enums.medsafety.MedSafetyAlertStatus;
import com.hospital.backend.model.medsafety.MedicationSafetyAlert;
import com.hospital.backend.repository.medsafety.MedicationSafetyAlertRepository;
import com.hospital.backend.service.medsafety.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/medication-safety/alerts")
@RequiredArgsConstructor
public class MedSafetyAlertController {

    private final MedicationSafetyAlertRepository alertRepository;
    private final PharmacistReviewService pharmacistReviewService;
    private final PrescriberAcknowledgementService prescriberAcknowledgementService;
    private final MedSafetyOverrideService overrideService;
    private final MedSafetyAlertLifecycleService lifecycleService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PHARMACIST')")
    public ResponseEntity<Page<MedicationSafetyAlert>> listAlerts(
            @RequestParam(required = false) MedSafetyAlertStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageable = PageRequest.of(page, Math.min(size, 100));
        if (status != null) {
            return ResponseEntity.ok(alertRepository.findByStatusOrderByCreatedAtDesc(status, pageable));
        }
        return ResponseEntity.ok(alertRepository.findAll(pageable));
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PHARMACIST')")
    public ResponseEntity<List<MedicationSafetyAlert>> patientAlerts(@PathVariable String patientId) {
        return ResponseEntity.ok(alertRepository.findByPatientIdOrderByCreatedAtDesc(patientId));
    }

    @PostMapping("/{alertId}/pharmacist-review")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<MedicationSafetyAlert> pharmacistReview(
            @PathVariable String alertId,
            @RequestBody Map<String, String> body,
            Authentication auth) {
        return ResponseEntity.ok(pharmacistReviewService.recordPharmacistReview(
                alertId, auth.getName(), body.get("notes")));
    }

    @PostMapping("/{alertId}/prescriber-acknowledge")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<MedicationSafetyAlert> prescriberAcknowledge(
            @PathVariable String alertId,
            @RequestBody Map<String, String> body,
            Authentication auth) {
        return ResponseEntity.ok(prescriberAcknowledgementService.acknowledge(
                alertId, auth.getName(), body.get("decision")));
    }

    @PostMapping("/{alertId}/override")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<MedicationSafetyAlert> overrideAlert(
            @PathVariable String alertId,
            @RequestBody Map<String, String> body,
            Authentication auth) {
        return ResponseEntity.ok(overrideService.overrideAlert(alertId, auth.getName(), body.get("reason")));
    }

    @PostMapping("/{alertId}/resolve")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PHARMACIST')")
    public ResponseEntity<MedicationSafetyAlert> resolveAlert(
            @PathVariable String alertId,
            @RequestBody Map<String, String> body,
            Authentication auth) {
        return ResponseEntity.ok(lifecycleService.resolve(alertId, auth.getName(), body.get("notes")));
    }
}
