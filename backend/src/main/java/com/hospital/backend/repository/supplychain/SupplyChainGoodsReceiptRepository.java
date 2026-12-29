package com.hospital.backend.repository.supplychain;

import com.hospital.backend.model.supplychain.SupplyChainGoodsReceipt;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface SupplyChainGoodsReceiptRepository extends MongoRepository<SupplyChainGoodsReceipt, String> {
    List<SupplyChainGoodsReceipt> findByFacilityIdOrderByReceivedAtDesc(String facilityId);
    List<SupplyChainGoodsReceipt> findByFacilityIdAndPurchaseOrderIdOrderByReceivedAtDesc(String facilityId, String purchaseOrderId);
    Optional<SupplyChainGoodsReceipt> findByFacilityIdAndIdempotencyKey(String facilityId, String idempotencyKey);
}
