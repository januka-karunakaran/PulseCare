package com.hospital.backend.repository.transport;

import com.hospital.backend.model.transport.TransitMedicationRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TransitMedicationRecordRepository extends MongoRepository<TransitMedicationRecord, String> {
}
