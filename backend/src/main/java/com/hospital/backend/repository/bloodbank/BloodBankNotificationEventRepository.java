package com.hospital.backend.repository.bloodbank;

import com.hospital.backend.model.bloodbank.BloodBankNotificationEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BloodBankNotificationEventRepository extends MongoRepository<BloodBankNotificationEvent, String> {
}
