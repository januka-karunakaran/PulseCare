package com.hospital.backend.repository;

import com.hospital.backend.model.RadiologyReadingAssignment;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface RadiologyReadingAssignmentRepository extends MongoRepository<RadiologyReadingAssignment, String> {
    Optional<RadiologyReadingAssignment> findByStudyInstanceUid(String studyInstanceUid);
}
