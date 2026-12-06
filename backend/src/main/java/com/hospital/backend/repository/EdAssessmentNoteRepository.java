package com.hospital.backend.repository;

import com.hospital.backend.model.EdAssessmentNote;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface EdAssessmentNoteRepository extends MongoRepository<EdAssessmentNote, String> {
    List<EdAssessmentNote> findByVisitId(String visitId);
}
