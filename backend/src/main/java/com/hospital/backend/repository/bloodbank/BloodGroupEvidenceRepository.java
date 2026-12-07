package com.hospital.backend.repository.bloodbank;

import com.hospital.backend.model.bloodbank.BloodGroupEvidence;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface BloodGroupEvidenceRepository extends MongoRepository<BloodGroupEvidence, String> {
    Optional<BloodGroupEvidence> findByUnitBarcode(String unitBarcode);
}
