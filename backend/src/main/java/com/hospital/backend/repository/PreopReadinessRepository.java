package com.hospital.backend.repository;

import com.hospital.backend.model.PreopReadinessRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface PreopReadinessRepository extends MongoRepository<PreopReadinessRecord, String> {
    Optional<PreopReadinessRecord> findByCaseId(String caseId);
}
