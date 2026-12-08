package com.hospital.backend.repository.insurance;

import com.hospital.backend.model.insurance.EligibilityVerificationEvidence;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EligibilityVerificationRepository extends MongoRepository<EligibilityVerificationEvidence, String> {
}
