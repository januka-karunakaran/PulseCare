package com.hospital.backend.repository.bloodbank;

import com.hospital.backend.model.bloodbank.BloodUnit;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface BloodUnitRepository extends MongoRepository<BloodUnit, String> {
    Optional<BloodUnit> findByUnitBarcode(String unitBarcode);
    List<BloodUnit> findBySiteCodeAndStatus(String siteCode, String status);
}
