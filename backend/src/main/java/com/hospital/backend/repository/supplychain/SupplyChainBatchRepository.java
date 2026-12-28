package com.hospital.backend.repository.supplychain;

import com.hospital.backend.enums.supplychain.SupplyChainBatchStatus;
import com.hospital.backend.model.supplychain.SupplyChainBatch;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SupplyChainBatchRepository extends MongoRepository<SupplyChainBatch, String> {
    Optional<SupplyChainBatch> findByFacilityIdAndItemIdAndLocationIdAndBatchNumber(
            String facilityId, String itemId, String locationId, String batchNumber);
    List<SupplyChainBatch> findByFacilityIdAndItemIdAndLocationIdOrderByExpiryDateAsc(
            String facilityId, String itemId, String locationId);
    List<SupplyChainBatch> findByFacilityIdAndStatusAndExpiryDateBefore(
            String facilityId, SupplyChainBatchStatus status, LocalDate date);
    List<SupplyChainBatch> findByFacilityIdAndStatusAndExpiryDateBetween(
            String facilityId, SupplyChainBatchStatus status, LocalDate start, LocalDate end);
    List<SupplyChainBatch> findByFacilityIdAndBatchNumber(String facilityId, String batchNumber);
}
