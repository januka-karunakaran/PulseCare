package com.hospital.backend.repository.cdss;

import com.hospital.backend.model.cdss.CdssEscalationRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CdssEscalationRecordRepository extends MongoRepository<CdssEscalationRecord, String> {
    List<CdssEscalationRecord> findByAlertIdOrderByEscalatedAtDesc(String alertId);
}
