package com.hospital.backend.repository.insurance;

import com.hospital.backend.model.insurance.ClaimAdjudicationEob;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ClaimAdjudicationEobRepository extends MongoRepository<ClaimAdjudicationEob, String> {
}
