package com.hospital.backend.repository.ehr;

import com.hospital.backend.model.ehr.EhrPatientHistory;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface EhrPatientHistoryRepository extends MongoRepository<EhrPatientHistory, String> {
    List<EhrPatientHistory> findByPatientId(String patientId);
}
