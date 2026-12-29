package com.hospital.backend.repository.supplychain;

import com.hospital.backend.enums.RequisitionStatus;
import com.hospital.backend.model.supplychain.SupplyChainRequisition;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface SupplyChainRequisitionRepository extends MongoRepository<SupplyChainRequisition, String> {
    Optional<SupplyChainRequisition> findByFacilityIdAndRequisitionNumber(String facilityId, String requisitionNumber);
    List<SupplyChainRequisition> findByFacilityIdOrderByCreatedAtDesc(String facilityId);
    List<SupplyChainRequisition> findByFacilityIdAndStatusOrderByCreatedAtDesc(String facilityId, RequisitionStatus status);
}
