package com.hospital.backend.repository.transport;

import com.hospital.backend.model.transport.TransportChargeRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface TransportChargeRecordRepository extends MongoRepository<TransportChargeRecord, String> {
    Optional<TransportChargeRecord> findByIdempotencyKey(String idempotencyKey);
}
