package com.hospital.backend.repository.supplychain;

import com.hospital.backend.model.supplychain.StockAdjustment;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface StockAdjustmentRepository extends MongoRepository<StockAdjustment, String> {
    List<StockAdjustment> findByFacilityIdOrderByRequestedAtDesc(String facilityId);
}
