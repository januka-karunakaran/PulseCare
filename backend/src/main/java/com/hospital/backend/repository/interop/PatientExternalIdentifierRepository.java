package com.hospital.backend.repository.interop;

import com.hospital.backend.model.interop.PatientExternalIdentifier;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface PatientExternalIdentifierRepository extends MongoRepository<PatientExternalIdentifier, String> {
    Optional<PatientExternalIdentifier> findByIdentifierSystemAndIdentifierValue(String system, String value);
    List<PatientExternalIdentifier> findByPatientId(String patientId);
}
