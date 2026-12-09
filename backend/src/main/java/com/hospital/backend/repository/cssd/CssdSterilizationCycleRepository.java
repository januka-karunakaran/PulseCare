package com.hospital.backend.repository.cssd;

import com.hospital.backend.model.cssd.CssdSterilizationCycle;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CssdSterilizationCycleRepository extends MongoRepository<CssdSterilizationCycle, String> {
}
