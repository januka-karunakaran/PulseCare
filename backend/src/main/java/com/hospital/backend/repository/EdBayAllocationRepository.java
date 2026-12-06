package com.hospital.backend.repository;

import com.hospital.backend.model.EdBayAllocation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface EdBayAllocationRepository extends MongoRepository<EdBayAllocation, String> {
    Optional<EdBayAllocation> findByIdempotencyKey(String idempotencyKey);
    boolean existsByBayIdAndActiveTrue(String bayId);
}
