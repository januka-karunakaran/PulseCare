package com.hospital.backend.repository.ehr;

import com.hospital.backend.model.ehr.EhrCarePlan;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface EhrCarePlanRepository extends MongoRepository<EhrCarePlan, String> {
    List<EhrCarePlan> findByPatientId(String patientId);
}
