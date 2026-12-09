package com.hospital.backend.repository.quality;

import com.hospital.backend.model.quality.QualityAuditExecution;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface QualityAuditExecutionRepository extends MongoRepository<QualityAuditExecution, String> {
}
