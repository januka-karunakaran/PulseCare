package com.hospital.backend.repository.bloodbank;

import com.hospital.backend.model.bloodbank.TransfusionAdministration;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface TransfusionAdministrationRepository extends MongoRepository<TransfusionAdministration, String> {
    Optional<TransfusionAdministration> findByIdempotencyKey(String idempotencyKey);
}
