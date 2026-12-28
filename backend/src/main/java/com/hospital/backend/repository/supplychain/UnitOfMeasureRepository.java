package com.hospital.backend.repository.supplychain;

import com.hospital.backend.model.supplychain.UnitOfMeasure;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface UnitOfMeasureRepository extends MongoRepository<UnitOfMeasure, String> {
    Optional<UnitOfMeasure> findByFacilityIdAndCode(String facilityId, String code);
    List<UnitOfMeasure> findByFacilityIdOrderByNameAsc(String facilityId);
}
