package com.hospital.backend.repository.interop;

import com.hospital.backend.model.interop.FhirValidationResult;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface FhirValidationResultRepository extends MongoRepository<FhirValidationResult, String> {
    List<FhirValidationResult> findTop50ByOrderByValidatedAtDesc();
}
