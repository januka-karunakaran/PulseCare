package com.hospital.backend.service.impl;

import com.hospital.backend.model.TriageAssessment;
import com.hospital.backend.repository.TriageAssessmentRepository;
import com.hospital.backend.service.TriageAssessmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class TriageAssessmentServiceImpl implements TriageAssessmentService {

    private final TriageAssessmentRepository repository;

    @Override
    public TriageAssessment assignTriage(String visitId, String policyVersion, String assignedCategory,
                                         String chiefComplaint, String notes, String clinicianId) {
        if (policyVersion == null || policyVersion.isBlank()) {
            throw new IllegalArgumentException("Approved triage policyVersion is required");
        }
        if (assignedCategory == null || assignedCategory.isBlank()) {
            throw new IllegalArgumentException("Clinician-selected triage category is required");
        }
        TriageAssessment assessment = TriageAssessment.builder()
                .visitId(visitId)
                .policyVersion(policyVersion)
                .assignedCategory(assignedCategory)
                .chiefComplaint(chiefComplaint)
                .notes(notes)
                .signedByClinicianId(clinicianId)
                .signedAt(Instant.now())
                .build();
        return repository.save(assessment);
    }
}
