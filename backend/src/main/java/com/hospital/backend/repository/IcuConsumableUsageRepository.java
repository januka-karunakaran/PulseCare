package com.hospital.backend.repository;

import com.hospital.backend.model.IcuConsumableUsage;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface IcuConsumableUsageRepository extends MongoRepository<IcuConsumableUsage, String> {
    Optional<IcuConsumableUsage> findByIdempotencyKey(String idempotencyKey);
}
