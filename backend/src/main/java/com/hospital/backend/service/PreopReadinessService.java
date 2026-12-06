package com.hospital.backend.service;

import com.hospital.backend.model.PreopReadinessRecord;

public interface PreopReadinessService {
    PreopReadinessRecord recordConsentReference(String caseId, String patientId, String docRef, String actorId);
    PreopReadinessRecord withdrawConsent(String caseId, String actorId);
    PreopReadinessRecord recordAnesthesiaAssessment(String caseId, String actorId);
    boolean isReadyForRoutineProgression(String caseId);
}
