package com.hospital.backend.repository;

import com.hospital.backend.model.EdChargeRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface EdChargeRepository extends MongoRepository<EdChargeRecord, String> {
    Optional<EdChargeRecord> findBySourceEventKey(String sourceEventKey);
}
