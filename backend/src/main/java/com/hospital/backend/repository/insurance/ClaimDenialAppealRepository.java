package com.hospital.backend.repository.insurance;

import com.hospital.backend.model.insurance.ClaimDenialAppeal;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ClaimDenialAppealRepository extends MongoRepository<ClaimDenialAppeal, String> {
    Optional<ClaimDenialAppeal> findByClaimNumber(String claimNumber);
}
