package com.hospital.backend.repository;

import com.hospital.backend.model.ImagingContrastEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ImagingContrastEventRepository extends MongoRepository<ImagingContrastEvent, String> {
}
