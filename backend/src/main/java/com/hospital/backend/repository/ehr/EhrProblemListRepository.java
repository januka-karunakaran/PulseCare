package com.hospital.backend.repository.ehr;

import com.hospital.backend.model.ehr.EhrProblemListEntry;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface EhrProblemListRepository extends MongoRepository<EhrProblemListEntry, String> {
    List<EhrProblemListEntry> findByPatientId(String patientId);
}
