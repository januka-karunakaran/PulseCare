package com.hospital.backend.repository.supplychain;

import com.hospital.backend.model.supplychain.LowStockAlert;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface LowStockAlertRepository extends MongoRepository<LowStockAlert, String> {
    Optional<LowStockAlert> findByFacilityIdAndItemIdAndLocationIdAndAlertStatusIn(
            String facilityId, String itemId, String locationId, List<String> statuses);
    List<LowStockAlert> findByFacilityIdAndAlertStatusOrderByCreatedAtDesc(String facilityId, String alertStatus);
    List<LowStockAlert> findByFacilityIdOrderByCreatedAtDesc(String facilityId);
}
