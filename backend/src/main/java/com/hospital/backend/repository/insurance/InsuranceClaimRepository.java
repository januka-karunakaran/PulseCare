package com.hospital.backend.repository.insurance;

import com.hospital.backend.model.insurance.InsuranceClaim;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface InsuranceClaimRepository extends MongoRepository<InsuranceClaim, String> {
    Optional<InsuranceClaim> findByClaimNumber(String claimNumber);
    Optional<InsuranceClaim> findByIdempotencyKey(String idempotencyKey);
    List<InsuranceClaim> findByPatientId(String patientId);
}
