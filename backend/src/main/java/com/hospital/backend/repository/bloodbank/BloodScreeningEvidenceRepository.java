package com.hospital.backend.repository.bloodbank;

import com.hospital.backend.model.bloodbank.BloodScreeningEvidence;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface BloodScreeningEvidenceRepository extends MongoRepository<BloodScreeningEvidence, String> {
    Optional<BloodScreeningEvidence> findByUnitBarcode(String unitBarcode);
}
