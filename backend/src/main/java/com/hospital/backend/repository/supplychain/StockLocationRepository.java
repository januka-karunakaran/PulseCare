package com.hospital.backend.repository.supplychain;

import com.hospital.backend.enums.supplychain.LocationType;
import com.hospital.backend.model.supplychain.StockLocation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface StockLocationRepository extends MongoRepository<StockLocation, String> {
    Optional<StockLocation> findByFacilityIdAndCode(String facilityId, String code);
    List<StockLocation> findByFacilityIdOrderByNameAsc(String facilityId);
    List<StockLocation> findByFacilityIdAndLocationTypeOrderByNameAsc(String facilityId, LocationType locationType);
    List<StockLocation> findByFacilityIdAndDepartmentOrderByNameAsc(String facilityId, String department);
}
