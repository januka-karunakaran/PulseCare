package com.hospital.backend.repository.medsafety;

import com.hospital.backend.model.medsafety.DrugInteractionAssessment;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DrugInteractionAssessmentRepository extends MongoRepository<DrugInteractionAssessment, String> {
    List<DrugInteractionAssessment> findByPatientIdOrderByAssessedAtDesc(String patientId);
}
