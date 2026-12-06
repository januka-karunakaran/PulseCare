package com.hospital.backend.repository;

import com.hospital.backend.model.SurgicalImplantRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.Optional;

public interface SurgicalImplantRepository extends MongoRepository<SurgicalImplantRecord, String> {
    @Query("{ 'udiOrSerialNumber': ?0 }")
    Optional<SurgicalImplantRecord> findByUdiOrSerialNumber(String udiOrSerialNumber);
}
