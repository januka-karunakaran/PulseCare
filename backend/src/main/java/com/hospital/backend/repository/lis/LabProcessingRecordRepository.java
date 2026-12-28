package com.hospital.backend.repository.lis;

import com.hospital.backend.model.lis.LabProcessingRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface LabProcessingRecordRepository extends MongoRepository<LabProcessingRecord, String> {
    List<LabProcessingRecord> findByLabOrderId(String labOrderId);
    List<LabProcessingRecord> findBySpecimenId(String specimenId);
}
