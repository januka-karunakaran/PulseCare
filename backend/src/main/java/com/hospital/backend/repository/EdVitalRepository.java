package com.hospital.backend.repository;

import com.hospital.backend.model.EdVitalObservation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface EdVitalRepository extends MongoRepository<EdVitalObservation, String> {
    List<EdVitalObservation> findByVisitIdOrderByRecordedAtDesc(String visitId);
}
