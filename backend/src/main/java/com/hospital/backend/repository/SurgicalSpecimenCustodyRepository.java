package com.hospital.backend.repository;

import com.hospital.backend.model.SurgicalSpecimenCustody;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface SurgicalSpecimenCustodyRepository extends MongoRepository<SurgicalSpecimenCustody, String> {
    Optional<SurgicalSpecimenCustody> findByContainerLabelId(String containerLabelId);
}
