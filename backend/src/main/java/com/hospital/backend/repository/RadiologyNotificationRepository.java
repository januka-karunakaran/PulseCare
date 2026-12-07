package com.hospital.backend.repository;

import com.hospital.backend.model.RadiologyNotificationEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface RadiologyNotificationRepository extends MongoRepository<RadiologyNotificationEvent, String> {
    Optional<RadiologyNotificationEvent> findBySourceEventKey(String sourceEventKey);
}
