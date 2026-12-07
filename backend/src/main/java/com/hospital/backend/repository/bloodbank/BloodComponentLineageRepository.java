package com.hospital.backend.repository.bloodbank;

import com.hospital.backend.model.bloodbank.BloodComponentLineage;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface BloodComponentLineageRepository extends MongoRepository<BloodComponentLineage, String> {
    Optional<BloodComponentLineage> findByChildUnitBarcode(String childUnitBarcode);
    List<BloodComponentLineage> findByParentUnitBarcode(String parentUnitBarcode);
}
