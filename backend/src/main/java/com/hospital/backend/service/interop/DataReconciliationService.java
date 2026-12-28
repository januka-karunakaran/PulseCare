package com.hospital.backend.service.interop;

import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.Patient;
import com.hospital.backend.model.User;
import com.hospital.backend.model.interop.ExternalReconciliationConflict;
import com.hospital.backend.repository.PatientRepository;
import com.hospital.backend.repository.interop.ExternalReconciliationConflictRepository;
import com.hospital.backend.security.AuthorizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DataReconciliationService {

    private final PatientRepository patientRepository;
    private final ExternalReconciliationConflictRepository conflictRepository;
    private final AuthorizationService authz;

    public List<ExternalReconciliationConflict> detectPatientDemographicsConflicts(
            String patientId,
            String sourceOrganizationId,
            Map<String, String> externalFields
    ) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found: " + patientId));
        List<ExternalReconciliationConflict> detected = new ArrayList<>();
        Instant now = Instant.now();

        checkField(patientId, sourceOrganizationId, "fullName", patient.getFullName(), externalFields.get("fullName"), now, detected);
        checkField(patientId, sourceOrganizationId, "gender", patient.getGender(), externalFields.get("gender"), now, detected);
        return detected;
    }

    public ExternalReconciliationConflict resolveConflict(String conflictId, String decision, String notes) {
        ExternalReconciliationConflict conflict = conflictRepository.findById(conflictId)
                .orElseThrow(() -> new ResourceNotFoundException("Reconciliation conflict not found: " + conflictId));
        User actor = authz.getCurrentUser();
        conflict.setStatus(decision);
        conflict.setReviewedByUserId(actor.getId());
        conflict.setReviewNotes(notes);
        conflict.setReviewedAt(Instant.now());
        return conflictRepository.save(conflict);
    }

    public List<ExternalReconciliationConflict> getPendingConflicts() {
        return conflictRepository.findByStatusOrderByDetectedAtDesc("PENDING_REVIEW");
    }

    private void checkField(String patientId, String orgId, String field, String internalVal, String externalVal,
                            Instant now, List<ExternalReconciliationConflict> out) {
        if (externalVal != null && !externalVal.isBlank()
                && (internalVal == null || !internalVal.equalsIgnoreCase(externalVal.trim()))) {
            out.add(conflictRepository.save(ExternalReconciliationConflict.builder()
                    .patientId(patientId)
                    .sourceOrganizationId(orgId)
                    .resourceType("Patient")
                    .fieldName(field)
                    .internalValue(internalVal)
                    .externalValue(externalVal.trim())
                    .status("PENDING_REVIEW")
                    .detectedAt(now)
                    .build()));
        }
    }
}
