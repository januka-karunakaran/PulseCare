package com.hospital.backend.repository;

import com.hospital.backend.model.EdMarRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface EdMarRepository extends MongoRepository<EdMarRecord, String> {
    Optional<EdMarRecord> findByIdempotencyKey(String idempotencyKey);
}
