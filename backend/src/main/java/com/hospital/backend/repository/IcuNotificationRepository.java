package com.hospital.backend.repository;

import com.hospital.backend.model.IcuNotificationEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface IcuNotificationRepository extends MongoRepository<IcuNotificationEvent, String> {
    Optional<IcuNotificationEvent> findBySourceEventKey(String sourceEventKey);
}
