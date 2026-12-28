package com.hospital.backend.repository.lis;

import com.hospital.backend.model.lis.LabResultVerificationRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface LabResultVerificationRecordRepository extends MongoRepository<LabResultVerificationRecord, String> {
    List<LabResultVerificationRecord> findByLabResultIdOrderByOccurredAtDesc(String labResultId);
}
