package com.hospital.backend.repository.quality;

import com.hospital.backend.model.quality.QualityCapaAction;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface QualityCapaActionRepository extends MongoRepository<QualityCapaAction, String> {
}
