package com.hospital.backend.repository;

import com.hospital.backend.model.IcuReferral;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface IcuReferralRepository extends MongoRepository<IcuReferral, String> {
    Optional<IcuReferral> findByIdempotencyKey(String idempotencyKey);
}
