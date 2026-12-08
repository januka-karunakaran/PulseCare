package com.hospital.backend.repository.ehr;

import com.hospital.backend.model.ehr.EhrProvenanceRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EhrProvenanceRepository extends MongoRepository<EhrProvenanceRecord, String> {
}
