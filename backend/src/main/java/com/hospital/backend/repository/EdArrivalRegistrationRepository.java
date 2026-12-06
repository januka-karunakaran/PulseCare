package com.hospital.backend.repository;

import com.hospital.backend.model.EdArrivalRegistration;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface EdArrivalRegistrationRepository extends MongoRepository<EdArrivalRegistration, String> {
    Optional<EdArrivalRegistration> findByIdempotencyKey(String idempotencyKey);
    Optional<EdArrivalRegistration> findByVisitId(String visitId);
}
