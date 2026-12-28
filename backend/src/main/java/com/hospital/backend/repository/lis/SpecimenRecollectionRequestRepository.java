package com.hospital.backend.repository.lis;

import com.hospital.backend.model.lis.SpecimenRecollectionRequest;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface SpecimenRecollectionRequestRepository extends MongoRepository<SpecimenRecollectionRequest, String> {
    Optional<SpecimenRecollectionRequest> findByOriginalSpecimenId(String originalSpecimenId);
    List<SpecimenRecollectionRequest> findByPatientIdOrderByRequestedAtDesc(String patientId);
}
