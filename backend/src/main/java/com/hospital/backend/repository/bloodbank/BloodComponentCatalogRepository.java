package com.hospital.backend.repository.bloodbank;

import com.hospital.backend.model.bloodbank.BloodComponentCatalog;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface BloodComponentCatalogRepository extends MongoRepository<BloodComponentCatalog, String> {
    Optional<BloodComponentCatalog> findByComponentCode(String componentCode);
}
