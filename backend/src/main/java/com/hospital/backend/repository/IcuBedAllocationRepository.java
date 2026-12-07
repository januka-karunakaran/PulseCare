package com.hospital.backend.repository;

import com.hospital.backend.model.IcuBedAllocation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface IcuBedAllocationRepository extends MongoRepository<IcuBedAllocation, String> {
    Optional<IcuBedAllocation> findByIdempotencyKey(String idempotencyKey);
    boolean existsByBedIdAndActiveTrue(String bedId);
}
