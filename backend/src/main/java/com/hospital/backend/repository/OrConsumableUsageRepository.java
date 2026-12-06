package com.hospital.backend.repository;

import com.hospital.backend.model.OrConsumableUsage;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface OrConsumableUsageRepository extends MongoRepository<OrConsumableUsage, String> {
    Optional<OrConsumableUsage> findByIdempotencyKey(String idempotencyKey);
}
