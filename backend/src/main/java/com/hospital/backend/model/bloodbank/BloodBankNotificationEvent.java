package com.hospital.backend.model.bloodbank;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "blood_bank_notifications")
public class BloodBankNotificationEvent {
    @Id
    private String id;
    private String eventType;
    private String redactedMessage;
    private String status = "PENDING";
    private Instant createdAtUtc = Instant.now();
}
