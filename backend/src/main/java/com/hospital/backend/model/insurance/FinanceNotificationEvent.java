package com.hospital.backend.model.insurance;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "insurance_finance_notifications")
public class FinanceNotificationEvent {
    @Id
    private String id;
    private String eventType;
    private String redactedMessage;
    private String status = "PENDING";
    private Instant createdAtUtc = Instant.now();
}
