package com.hospital.backend.repository;

import com.hospital.backend.model.EdDisposition;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface EdDispositionRepository extends MongoRepository<EdDisposition, String> {
    Optional<EdDisposition> findByIdempotencyKey(String idempotencyKey);
}
