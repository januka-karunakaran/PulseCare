package com.hospital.backend.repository.supplychain;

import com.hospital.backend.model.supplychain.QuarantineRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface QuarantineRecordRepository extends MongoRepository<QuarantineRecord, String> {
    List<QuarantineRecord> findByFacilityIdOrderByQuarantinedAtDesc(String facilityId);
    List<QuarantineRecord> findByFacilityIdAndStatusOrderByQuarantinedAtDesc(String facilityId, String status);
}
