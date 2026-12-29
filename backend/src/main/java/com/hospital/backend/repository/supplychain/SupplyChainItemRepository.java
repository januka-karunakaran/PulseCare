package com.hospital.backend.repository.supplychain;

import com.hospital.backend.enums.supplychain.InventoryClassification;
import com.hospital.backend.enums.supplychain.InventoryItemStatus;
import com.hospital.backend.model.supplychain.SupplyChainItem;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface SupplyChainItemRepository extends MongoRepository<SupplyChainItem, String> {
    Optional<SupplyChainItem> findByFacilityIdAndSku(String facilityId, String sku);
    List<SupplyChainItem> findByFacilityIdOrderByNameAsc(String facilityId);
    List<SupplyChainItem> findByFacilityIdAndClassificationOrderByNameAsc(String facilityId, InventoryClassification classification);
    List<SupplyChainItem> findByFacilityIdAndStatusOrderByNameAsc(String facilityId, InventoryItemStatus status);
}
