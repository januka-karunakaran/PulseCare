package com.hospital.backend.service.impl;

import com.hospital.backend.enums.ConsentReferenceStatus;
import com.hospital.backend.model.PreopReadinessRecord;
import com.hospital.backend.repository.PreopReadinessRepository;
import com.hospital.backend.service.PreopReadinessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class PreopReadinessServiceImpl implements PreopReadinessService {

    private final PreopReadinessRepository preopRepository;

    @Override
    public PreopReadinessRecord recordConsentReference(String caseId, String patientId, String docRef, String actorId) {
        PreopReadinessRecord rec = preopRepository.findByCaseId(caseId)
                .orElseGet(() -> PreopReadinessRecord.builder().caseId(caseId).patientId(patientId).build());
        if (!rec.getPatientId().equals(patientId)) {
            throw new IllegalArgumentException("Patient ID mismatch for case: " + caseId);
        }
        rec.setConsentDocumentRef(docRef);
        rec.setConsentStatus(ConsentReferenceStatus.RECORDED);
        rec.setConsentRecordedBy(actorId);
        rec.setConsentRecordedAt(Instant.now());
        return preopRepository.save(rec);
    }

    @Override
    public PreopReadinessRecord withdrawConsent(String caseId, String actorId) {
        PreopReadinessRecord rec = preopRepository.findByCaseId(caseId)
                .orElseThrow(() -> new IllegalArgumentException("Preop record not found for case: " + caseId));
        rec.setConsentStatus(ConsentReferenceStatus.WITHDRAWN);
        rec.setConsentWithdrawnAt(Instant.now());
        return preopRepository.save(rec);
    }

    @Override
    public PreopReadinessRecord recordAnesthesiaAssessment(String caseId, String actorId) {
        PreopReadinessRecord rec = preopRepository.findByCaseId(caseId)
                .orElseThrow(() -> new IllegalArgumentException("Preop record not found for case: " + caseId));
        rec.setAnesthesiaAssessmentCompleted(true);
        rec.setAnesthesiaAssessedBy(actorId);
        return preopRepository.save(rec);
    }

    @Override
    public boolean isReadyForRoutineProgression(String caseId) {
        return preopRepository.findByCaseId(caseId)
                .map(r -> r.getConsentStatus() == ConsentReferenceStatus.RECORDED && r.isAnesthesiaAssessmentCompleted())
                .orElse(false);
    }
}
