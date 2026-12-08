package com.hospital.backend.repository.ehr;

import com.hospital.backend.model.ehr.EhrAllergyRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface EhrAllergyRecordRepository extends MongoRepository<EhrAllergyRecord, String> {
    List<EhrAllergyRecord> findByPatientId(String patientId);
}
