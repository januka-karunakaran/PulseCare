package com.hospital.backend.repository.supplychain;

import com.hospital.backend.model.supplychain.SupplierCatalogPrice;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface SupplierCatalogPriceRepository extends MongoRepository<SupplierCatalogPrice, String> {
    List<SupplierCatalogPrice> findByFacilityIdAndSupplierIdAndItemIdOrderByEffectiveFromDesc(
            String facilityId, String supplierId, String itemId);
    List<SupplierCatalogPrice> findByFacilityIdAndItemIdAndActiveTrueOrderByQuotedUnitPriceLkrAsc(
            String facilityId, String itemId);
    List<SupplierCatalogPrice> findByFacilityIdAndSupplierIdOrderByEffectiveFromDesc(
            String facilityId, String supplierId);
}
