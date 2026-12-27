package com.hospital.backend.repository.cdss;

import com.hospital.backend.model.cdss.News2Assessment;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface News2AssessmentRepository extends MongoRepository<News2Assessment, String> {
    List<News2Assessment> findByPatientIdOrderByCalculatedAtDesc(String patientId);
}
