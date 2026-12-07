package com.hospital.backend.repository.bloodbank;

import com.hospital.backend.model.bloodbank.BloodSupplierIntake;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface BloodSupplierIntakeRepository extends MongoRepository<BloodSupplierIntake, String> {
    Optional<BloodSupplierIntake> findByExternalUnitId(String externalUnitId);
}
