package com.hospital.backend.repository;

import com.hospital.backend.model.PacuRecoveryRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface PacuRecoveryRepository extends MongoRepository<PacuRecoveryRecord, String> {
    Optional<PacuRecoveryRecord> findByCaseId(String caseId);
    boolean existsByPacuBedIdAndActiveInPacuTrue(String pacuBedId);
}
