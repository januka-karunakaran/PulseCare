package com.hospital.backend.repository.supplychain;

import com.hospital.backend.model.supplychain.UnitConversionRule;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface UnitConversionRuleRepository extends MongoRepository<UnitConversionRule, String> {
    Optional<UnitConversionRule> findByFacilityIdAndFromUnitCodeAndToUnitCode(
            String facilityId, String fromUnitCode, String toUnitCode);
    List<UnitConversionRule> findByFacilityId(String facilityId);
}
