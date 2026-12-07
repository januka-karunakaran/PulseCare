package com.hospital.backend.repository.bloodbank;

import com.hospital.backend.model.bloodbank.TransfusionSpecimenCustody;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface TransfusionSpecimenCustodyRepository extends MongoRepository<TransfusionSpecimenCustody, String> {
    Optional<TransfusionSpecimenCustody> findBySpecimenId(String specimenId);
}
