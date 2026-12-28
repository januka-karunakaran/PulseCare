package com.hospital.backend.repository.supplychain;

import com.hospital.backend.enums.SupplierStatus;
import com.hospital.backend.model.supplychain.SupplyChainSupplier;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface SupplyChainSupplierRepository extends MongoRepository<SupplyChainSupplier, String> {
    Optional<SupplyChainSupplier> findByFacilityIdAndSupplierCode(String facilityId, String supplierCode);
    List<SupplyChainSupplier> findByFacilityIdOrderByNameAsc(String facilityId);
    List<SupplyChainSupplier> findByFacilityIdAndStatusOrderByNameAsc(String facilityId, SupplierStatus status);
}
