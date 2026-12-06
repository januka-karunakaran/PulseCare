package com.hospital.backend.repository;

import com.hospital.backend.model.EdNotificationEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface EdNotificationRepository extends MongoRepository<EdNotificationEvent, String> {
    Optional<EdNotificationEvent> findBySourceEventKey(String sourceEventKey);
}
