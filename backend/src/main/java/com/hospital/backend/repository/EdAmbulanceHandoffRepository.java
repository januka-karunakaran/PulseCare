package com.hospital.backend.repository;

import com.hospital.backend.model.EdAmbulanceHandoff;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface EdAmbulanceHandoffRepository extends MongoRepository<EdAmbulanceHandoff, String> {
    Optional<EdAmbulanceHandoff> findByVisitId(String visitId);
}
