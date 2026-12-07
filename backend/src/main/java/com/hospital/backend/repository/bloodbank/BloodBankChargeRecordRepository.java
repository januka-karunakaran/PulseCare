package com.hospital.backend.repository.bloodbank;

import com.hospital.backend.model.bloodbank.BloodBankChargeRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface BloodBankChargeRecordRepository extends MongoRepository<BloodBankChargeRecord, String> {
    Optional<BloodBankChargeRecord> findByIdempotencyKey(String idempotencyKey);
}
