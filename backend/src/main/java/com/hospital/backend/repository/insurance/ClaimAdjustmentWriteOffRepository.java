package com.hospital.backend.repository.insurance;

import com.hospital.backend.model.insurance.ClaimAdjustmentWriteOff;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ClaimAdjustmentWriteOffRepository extends MongoRepository<ClaimAdjustmentWriteOff, String> {
    Optional<ClaimAdjustmentWriteOff> findByIdempotencyKey(String idempotencyKey);
}
