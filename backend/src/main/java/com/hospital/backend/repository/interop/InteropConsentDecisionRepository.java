package com.hospital.backend.repository.interop;

import com.hospital.backend.model.interop.InteropConsentDecision;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface InteropConsentDecisionRepository extends MongoRepository<InteropConsentDecision, String> {
    List<InteropConsentDecision> findByPatientIdOrderByEvaluatedAtDesc(String patientId);
    List<InteropConsentDecision> findTop50ByOrderByEvaluatedAtDesc();
}
