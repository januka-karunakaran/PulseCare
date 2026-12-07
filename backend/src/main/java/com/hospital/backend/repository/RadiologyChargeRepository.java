package com.hospital.backend.repository;

import com.hospital.backend.model.RadiologyChargeRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface RadiologyChargeRepository extends MongoRepository<RadiologyChargeRecord, String> {
    Optional<RadiologyChargeRecord> findBySourceEventKey(String sourceEventKey);
}
