package com.hospital.backend.controller.medsafety;

import com.hospital.backend.model.medsafety.MedicationIdentity;
import com.hospital.backend.model.medsafety.MedicationReconciliationSession;
import com.hospital.backend.repository.medsafety.MedicationReconciliationSessionRepository;
import com.hospital.backend.service.medsafety.MedicationDiscrepancyService;
import com.hospital.backend.service.medsafety.MedicationReconciliationService;
import com.hospital.backend.service.medsafety.MedicationReconciliationSignOffService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/medication-safety/reconciliation")
@RequiredArgsConstructor
public class MedicationReconciliationController {

    private final MedicationReconciliationService reconciliationService;
    private final MedicationDiscrepancyService discrepancyService;
    private final MedicationReconciliationSignOffService signOffService;
    private final MedicationReconciliationSessionRepository sessionRepository;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PHARMACIST')")
    public ResponseEntity<MedicationReconciliationSession> start(
            @RequestBody StartReconciliationRequest req,
            Authentication auth) {
        return ResponseEntity.ok(reconciliationService.startReconciliation(
                req.getPatientId(), req.getEncounterId(), req.getListSource(),
                req.getReportedMedications(), auth.getName()));
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PHARMACIST')")
    public ResponseEntity<List<MedicationReconciliationSession>> history(@PathVariable String patientId) {
        return ResponseEntity.ok(sessionRepository.findByPatientIdOrderByInitiatedAtDesc(patientId));
    }

    @PostMapping("/{sessionId}/discrepancies/{discrepancyId}/resolve")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PHARMACIST')")
    public ResponseEntity<MedicationReconciliationSession> resolveDiscrepancy(
            @PathVariable String sessionId,
            @PathVariable String discrepancyId,
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(discrepancyService.resolveDiscrepancy(sessionId, discrepancyId, body.get("decision")));
    }

    @PostMapping("/{sessionId}/sign-off")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PHARMACIST')")
    public ResponseEntity<MedicationReconciliationSession> signOff(
            @PathVariable String sessionId,
            @RequestBody(required = false) Map<String, String> body,
            Authentication auth) {
        String notes = body != null ? body.get("notes") : null;
        return ResponseEntity.ok(signOffService.signOff(sessionId, auth.getName(), notes));
    }

    @Data
    public static class StartReconciliationRequest {
        private String patientId;
        private String encounterId;
        private String listSource;
        private List<MedicationIdentity> reportedMedications;
    }
}
