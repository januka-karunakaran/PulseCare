package com.hospital.backend.repository;

import com.hospital.backend.model.SurgicalCountRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface SurgicalCountRepository extends MongoRepository<SurgicalCountRecord, String> {
    List<SurgicalCountRecord> findByCaseId(String caseId);
    boolean existsByCaseIdAndDiscrepancyTrueAndResolvedFalse(String caseId);
}
