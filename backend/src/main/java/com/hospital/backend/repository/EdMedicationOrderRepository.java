package com.hospital.backend.repository;

import com.hospital.backend.model.EdMedicationOrder;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface EdMedicationOrderRepository extends MongoRepository<EdMedicationOrder, String> {
    Optional<EdMedicationOrder> findByIdempotencyKey(String idempotencyKey);
}
