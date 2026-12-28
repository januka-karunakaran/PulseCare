package com.hospital.backend.repository.lis;

import com.hospital.backend.model.lis.LabQualityControlRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface LabQualityControlRecordRepository extends MongoRepository<LabQualityControlRecord, String> {
    Optional<LabQualityControlRecord> findFirstByTestCodeOrderByPerformedAtDesc(String testCode);
    List<LabQualityControlRecord> findByTestCodeOrderByPerformedAtDesc(String testCode);
    List<LabQualityControlRecord> findTop50ByOrderByPerformedAtDesc();
}
