package com.hospital.backend.repository.bloodbank;

import com.hospital.backend.model.bloodbank.TransfusionRequest;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface TransfusionRequestRepository extends MongoRepository<TransfusionRequest, String> {
    Optional<TransfusionRequest> findByIdempotencyKey(String idempotencyKey);
    List<TransfusionRequest> findByPatientId(String patientId);
}
