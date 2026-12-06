package com.hospital.backend.repository;

import com.hospital.backend.model.TriageAssessment;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface TriageAssessmentRepository extends MongoRepository<TriageAssessment, String> {
    Optional<TriageAssessment> findByVisitId(String visitId);
}
