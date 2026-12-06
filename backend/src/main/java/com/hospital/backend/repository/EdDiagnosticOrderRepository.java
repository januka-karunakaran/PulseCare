package com.hospital.backend.repository;

import com.hospital.backend.model.EdDiagnosticOrder;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface EdDiagnosticOrderRepository extends MongoRepository<EdDiagnosticOrder, String> {
    Optional<EdDiagnosticOrder> findByIdempotencyKey(String idempotencyKey);
}
