package com.hospital.backend.repository;

import com.hospital.backend.model.AnesthesiaRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AnesthesiaRecordRepository extends MongoRepository<AnesthesiaRecord, String> {
    List<AnesthesiaRecord> findByCaseId(String caseId);
}
