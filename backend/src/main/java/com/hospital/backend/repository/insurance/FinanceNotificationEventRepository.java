package com.hospital.backend.repository.insurance;

import com.hospital.backend.model.insurance.FinanceNotificationEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FinanceNotificationEventRepository extends MongoRepository<FinanceNotificationEvent, String> {
}
