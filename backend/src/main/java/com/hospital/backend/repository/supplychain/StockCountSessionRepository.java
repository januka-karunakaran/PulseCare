package com.hospital.backend.repository.supplychain;

import com.hospital.backend.model.supplychain.StockCountSession;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface StockCountSessionRepository extends MongoRepository<StockCountSession, String> {
    List<StockCountSession> findByFacilityIdOrderByCreatedAtDesc(String facilityId);
}
