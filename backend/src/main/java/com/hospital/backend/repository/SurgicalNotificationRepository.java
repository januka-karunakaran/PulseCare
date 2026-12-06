package com.hospital.backend.repository;

import com.hospital.backend.model.SurgicalNotificationEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface SurgicalNotificationRepository extends MongoRepository<SurgicalNotificationEvent, String> {
    Optional<SurgicalNotificationEvent> findBySourceEventKey(String sourceEventKey);
}
