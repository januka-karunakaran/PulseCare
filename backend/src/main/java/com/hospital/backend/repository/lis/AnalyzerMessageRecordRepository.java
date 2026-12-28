package com.hospital.backend.repository.lis;

import com.hospital.backend.model.lis.AnalyzerMessageRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface AnalyzerMessageRecordRepository extends MongoRepository<AnalyzerMessageRecord, String> {
    Optional<AnalyzerMessageRecord> findByMessageControlId(String messageControlId);
    List<AnalyzerMessageRecord> findTop50ByOrderByReceivedAtDesc();
}
