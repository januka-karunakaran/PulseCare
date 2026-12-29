package com.hospital.backend.repository.supplychain;

import com.hospital.backend.enums.supplychain.StockStatus;
import com.hospital.backend.model.supplychain.StockBalance;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface StockBalanceRepository extends MongoRepository<StockBalance, String> {
    Optional<StockBalance> findByFacilityIdAndItemIdAndLocationId(String facilityId, String itemId, String locationId);
    List<StockBalance> findByFacilityIdAndLocationId(String facilityId, String locationId);
    List<StockBalance> findByFacilityIdAndItemId(String facilityId, String itemId);
    List<StockBalance> findByFacilityIdAndStockStatus(String facilityId, StockStatus stockStatus);
    List<StockBalance> findByFacilityId(String facilityId);
}
