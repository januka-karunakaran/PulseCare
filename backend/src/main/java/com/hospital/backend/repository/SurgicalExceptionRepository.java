package com.hospital.backend.repository;

import com.hospital.backend.model.SurgicalExceptionEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface SurgicalExceptionRepository extends MongoRepository<SurgicalExceptionEvent, String> {
    Optional<SurgicalExceptionEvent> findByIdempotencyKey(String idempotencyKey);
}
