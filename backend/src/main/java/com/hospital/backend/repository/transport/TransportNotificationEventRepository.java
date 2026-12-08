package com.hospital.backend.repository.transport;

import com.hospital.backend.model.transport.TransportNotificationEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TransportNotificationEventRepository extends MongoRepository<TransportNotificationEvent, String> {
}
