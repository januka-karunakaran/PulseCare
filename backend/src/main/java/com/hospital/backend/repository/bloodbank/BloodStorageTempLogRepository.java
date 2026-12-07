package com.hospital.backend.repository.bloodbank;

import com.hospital.backend.model.bloodbank.BloodStorageTempLog;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface BloodStorageTempLogRepository extends MongoRepository<BloodStorageTempLog, String> {
    List<BloodStorageTempLog> findBySiteCode(String siteCode);
}
