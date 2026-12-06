package com.hospital.backend.repository;

import com.hospital.backend.model.SurgicalChargeRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface SurgicalChargeRepository extends MongoRepository<SurgicalChargeRecord, String> {
    Optional<SurgicalChargeRecord> findBySourceEventKey(String sourceEventKey);
    List<SurgicalChargeRecord> findByCaseId(String caseId);
}
