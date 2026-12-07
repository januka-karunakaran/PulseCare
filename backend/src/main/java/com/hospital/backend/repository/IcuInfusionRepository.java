package com.hospital.backend.repository;

import com.hospital.backend.model.IcuInfusionRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface IcuInfusionRepository extends MongoRepository<IcuInfusionRecord, String> {
    Optional<IcuInfusionRecord> findByIdempotencyKey(String idempotencyKey);
}
