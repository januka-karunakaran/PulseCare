package com.hospital.backend.repository.supplychain;

import com.hospital.backend.model.supplychain.InventoryValuationSnapshot;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface InventoryValuationSnapshotRepository extends MongoRepository<InventoryValuationSnapshot, String> {
    List<InventoryValuationSnapshot> findByFacilityIdOrderByCapturedAtDesc(String facilityId);
    List<InventoryValuationSnapshot> findByFacilityIdAndLocationIdOrderByCapturedAtDesc(String facilityId, String locationId);
}
