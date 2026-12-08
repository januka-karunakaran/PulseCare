package com.hospital.backend.repository.ehr;

import com.hospital.backend.model.ehr.EhrNotificationEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EhrNotificationEventRepository extends MongoRepository<EhrNotificationEvent, String> {
}
