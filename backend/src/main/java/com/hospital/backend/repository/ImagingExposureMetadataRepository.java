package com.hospital.backend.repository;

import com.hospital.backend.model.ImagingExposureMetadata;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ImagingExposureMetadataRepository extends MongoRepository<ImagingExposureMetadata, String> {
}
