package com.hospital.backend.repository.ehr;

import com.hospital.backend.model.ehr.EhrDocumentMetadata;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface EhrDocumentMetadataRepository extends MongoRepository<EhrDocumentMetadata, String> {
    Optional<EhrDocumentMetadata> findByDocumentId(String documentId);
    List<EhrDocumentMetadata> findByPatientId(String patientId);
}
