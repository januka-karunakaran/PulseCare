package com.hospital.backend.repository;

import com.hospital.backend.model.EdBay;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EdBayRepository extends MongoRepository<EdBay, String> {
    boolean existsBySiteIdAndZoneCodeAndBayCode(String siteId, String zoneCode, String bayCode);
}
