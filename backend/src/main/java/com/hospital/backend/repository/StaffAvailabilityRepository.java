package com.hospital.backend.repository;

import com.hospital.backend.model.StaffAvailability;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StaffAvailabilityRepository extends MongoRepository<StaffAvailability, String> {
    Optional<StaffAvailability> findByUserId(String userId);
}
