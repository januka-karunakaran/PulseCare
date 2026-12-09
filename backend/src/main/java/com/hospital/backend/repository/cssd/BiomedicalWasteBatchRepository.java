package com.hospital.backend.repository.cssd;

import com.hospital.backend.model.cssd.BiomedicalWasteBatch;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BiomedicalWasteBatchRepository extends MongoRepository<BiomedicalWasteBatch, String> {
}
