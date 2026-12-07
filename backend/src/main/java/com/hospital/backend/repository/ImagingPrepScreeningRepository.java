package com.hospital.backend.repository;

import com.hospital.backend.model.ImagingPrepScreening;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ImagingPrepScreeningRepository extends MongoRepository<ImagingPrepScreening, String> {
    Optional<ImagingPrepScreening> findByOrderId(String orderId);
}
