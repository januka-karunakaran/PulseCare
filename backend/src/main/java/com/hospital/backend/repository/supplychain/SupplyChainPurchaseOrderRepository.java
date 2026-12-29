package com.hospital.backend.repository.supplychain;

import com.hospital.backend.enums.PurchaseOrderStatus;
import com.hospital.backend.model.supplychain.SupplyChainPurchaseOrder;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface SupplyChainPurchaseOrderRepository extends MongoRepository<SupplyChainPurchaseOrder, String> {
    Optional<SupplyChainPurchaseOrder> findByFacilityIdAndPoNumber(String facilityId, String poNumber);
    List<SupplyChainPurchaseOrder> findByFacilityIdOrderByCreatedAtDesc(String facilityId);
    List<SupplyChainPurchaseOrder> findByFacilityIdAndStatusOrderByCreatedAtDesc(String facilityId, PurchaseOrderStatus status);
    List<SupplyChainPurchaseOrder> findByFacilityIdAndSupplierIdOrderByCreatedAtDesc(String facilityId, String supplierId);
}
