package com.hospital.backend.repository.quality;

import com.hospital.backend.model.quality.QualityAuditTemplate;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface QualityAuditTemplateRepository extends MongoRepository<QualityAuditTemplate, String> {
}
