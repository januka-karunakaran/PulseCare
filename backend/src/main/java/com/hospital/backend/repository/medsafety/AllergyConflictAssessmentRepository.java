package com.hospital.backend.repository.medsafety;

import com.hospital.backend.model.medsafety.AllergyConflictAssessment;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AllergyConflictAssessmentRepository extends MongoRepository<AllergyConflictAssessment, String> {
    List<AllergyConflictAssessment> findByPatientIdOrderByAssessedAtDesc(String patientId);
}
