package com.hospital.backend.controller.medsafety;

import com.hospital.backend.dto.medsafety.MedicationSafetyAggregateResult;
import com.hospital.backend.dto.medsafety.PatientMedicationProfileDto;
import com.hospital.backend.model.medsafety.MedicationIdentity;
import com.hospital.backend.model.medsafety.PatientDoseContext;
import com.hospital.backend.model.medsafety.StructuredDoseOrder;
import com.hospital.backend.service.medsafety.*;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medication-safety")
@RequiredArgsConstructor
public class MedSafetyAssessmentController {

    private final PatientMedicationProfileService profileService;
    private final MedicationSafetyAssessmentService assessmentService;
    private final MedSafetyAlertGenerationService alertGenerationService;
    private final ContextAwareDoseAssessmentService doseAssessmentService;

    @GetMapping("/profile/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PHARMACIST')")
    public ResponseEntity<PatientMedicationProfileDto> getProfile(@PathVariable String patientId) {
        return ResponseEntity.ok(profileService.getProfile(patientId));
    }

    @PostMapping("/assess")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PHARMACIST')")
    public ResponseEntity<MedicationSafetyAggregateResult> assess(
            @RequestBody AssessRequest req,
            Authentication auth) {
        MedicationSafetyAggregateResult result = assessmentService.runAssessment(req.getPatientId(), req.getMedications());
        alertGenerationService.generateFromAggregate(result, auth.getName());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/dose/validate")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PHARMACIST')")
    public ResponseEntity<ContextAwareDoseAssessmentService.DoseAssessmentOutcome> validateDose(
            @RequestBody DoseValidateRequest req) {
        return ResponseEntity.ok(doseAssessmentService.assess(req.getOrder(), req.getContext()));
    }

    @Data
    public static class AssessRequest {
        private String patientId;
        private List<MedicationIdentity> medications;
    }

    @Data
    public static class DoseValidateRequest {
        private StructuredDoseOrder order;
        private PatientDoseContext context;
    }
}
