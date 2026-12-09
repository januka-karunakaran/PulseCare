package com.hospital.backend.repository.quality;

import com.hospital.backend.model.quality.QualityRootCauseAnalysis;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface QualityRootCauseAnalysisRepository extends MongoRepository<QualityRootCauseAnalysis, String> {
}
