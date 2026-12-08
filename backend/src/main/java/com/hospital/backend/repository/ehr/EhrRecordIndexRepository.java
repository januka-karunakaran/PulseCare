package com.hospital.backend.repository.ehr;

import com.hospital.backend.model.ehr.EhrRecordIndex;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface EhrRecordIndexRepository extends MongoRepository<EhrRecordIndex, String> {
    Optional<EhrRecordIndex> findByPatientId(String patientId);
}
