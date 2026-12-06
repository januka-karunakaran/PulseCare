package com.hospital.backend.repository;

import com.hospital.backend.enums.SurgicalCaseStatus;
import com.hospital.backend.model.SurgicalCase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface SurgicalCaseRepository extends MongoRepository<SurgicalCase, String> {
    Optional<SurgicalCase> findByCaseNumber(String caseNumber);
    Optional<SurgicalCase> findByIdempotencyKey(String idempotencyKey);
    Page<SurgicalCase> findByPatientId(String patientId, Pageable pageable);
    Page<SurgicalCase> findByStatus(SurgicalCaseStatus status, Pageable pageable);
}
