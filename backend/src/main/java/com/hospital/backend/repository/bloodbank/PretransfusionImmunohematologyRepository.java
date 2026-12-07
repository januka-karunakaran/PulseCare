package com.hospital.backend.repository.bloodbank;

import com.hospital.backend.model.bloodbank.PretransfusionImmunohematology;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface PretransfusionImmunohematologyRepository extends MongoRepository<PretransfusionImmunohematology, String> {
    Optional<PretransfusionImmunohematology> findBySpecimenId(String specimenId);
}
