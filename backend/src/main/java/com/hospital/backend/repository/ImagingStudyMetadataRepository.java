package com.hospital.backend.repository;

import com.hospital.backend.model.ImagingStudyMetadata;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ImagingStudyMetadataRepository extends MongoRepository<ImagingStudyMetadata, String> {
    Optional<ImagingStudyMetadata> findByStudyInstanceUid(String studyInstanceUid);
    Optional<ImagingStudyMetadata> findByAccessionNumber(String accessionNumber);
}
