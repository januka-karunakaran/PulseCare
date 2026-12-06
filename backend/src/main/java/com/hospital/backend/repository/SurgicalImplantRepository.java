package com.hospital.backend.repository;

import com.hospital.backend.model.SurgicalImplantRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface SurgicalImplantRepository extends MongoRepository<SurgicalImplantRecord, String> {
    Optional<SurgicalImplantRecord> findByUdiOrSerialNumber(String udiOrSerialNumber);
}
