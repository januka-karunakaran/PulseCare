package com.hospital.backend.repository.insurance;

import com.hospital.backend.model.insurance.PriorAuthorizationRequest;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface PriorAuthorizationRepository extends MongoRepository<PriorAuthorizationRequest, String> {
    Optional<PriorAuthorizationRequest> findByIdempotencyKey(String idempotencyKey);
    Optional<PriorAuthorizationRequest> findByPreauthNumber(String preauthNumber);
}
