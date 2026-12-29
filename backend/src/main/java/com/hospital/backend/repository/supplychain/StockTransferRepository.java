package com.hospital.backend.repository.supplychain;

import com.hospital.backend.model.supplychain.StockTransfer;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface StockTransferRepository extends MongoRepository<StockTransfer, String> {
    List<StockTransfer> findByFacilityIdOrderByCreatedAtDesc(String facilityId);
}
