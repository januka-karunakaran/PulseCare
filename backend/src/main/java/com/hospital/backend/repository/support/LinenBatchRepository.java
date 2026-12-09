package com.hospital.backend.repository.support;

import com.hospital.backend.model.support.LinenBatch;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface LinenBatchRepository extends MongoRepository<LinenBatch, String> {
}
