package com.hospital.backend.repository;

import com.hospital.backend.model.RadiologyOrder;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface RadiologyOrderRepository extends MongoRepository<RadiologyOrder, String> {
    Optional<RadiologyOrder> findByIdempotencyKey(String idempotencyKey);
}
