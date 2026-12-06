package com.hospital.backend.repository;

import com.hospital.backend.model.PacuHandoff;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface PacuHandoffRepository extends MongoRepository<PacuHandoff, String> {
    Optional<PacuHandoff> findByCaseId(String caseId);
}
