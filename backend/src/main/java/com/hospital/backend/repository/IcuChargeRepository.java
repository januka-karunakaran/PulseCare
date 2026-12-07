package com.hospital.backend.repository;

import com.hospital.backend.model.IcuChargeRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface IcuChargeRepository extends MongoRepository<IcuChargeRecord, String> {
    Optional<IcuChargeRecord> findBySourceEventKey(String sourceEventKey);
}
