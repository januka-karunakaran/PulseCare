package com.hospital.backend.repository.supplychain;

import com.hospital.backend.model.supplychain.SupplyChainCategory;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface SupplyChainCategoryRepository extends MongoRepository<SupplyChainCategory, String> {
    Optional<SupplyChainCategory> findByFacilityIdAndCode(String facilityId, String code);
    List<SupplyChainCategory> findByFacilityIdOrderByNameAsc(String facilityId);
    List<SupplyChainCategory> findByFacilityIdAndParentCategoryIdOrderByNameAsc(String facilityId, String parentCategoryId);
}
