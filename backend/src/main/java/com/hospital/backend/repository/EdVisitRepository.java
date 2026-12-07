package com.hospital.backend.repository;

import com.hospital.backend.model.EdVisit;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface EdVisitRepository extends MongoRepository<EdVisit, String> {
    Optional<EdVisit> findByIdempotencyKey(String idempotencyKey);
    Optional<EdVisit> findByVisitNumber(String visitNumber);
}
