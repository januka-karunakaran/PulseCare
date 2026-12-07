package com.hospital.backend.service;

import com.hospital.backend.model.TriageAssessment;

public interface TriageAssessmentService {
    TriageAssessment assignTriage(String visitId, String policyVersion, String assignedCategory,
                                  String chiefComplaint, String notes, String clinicianId);
}
