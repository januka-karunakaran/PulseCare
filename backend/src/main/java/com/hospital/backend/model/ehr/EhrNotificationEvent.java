package com.hospital.backend.model.ehr;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "ehr_notifications")
public class EhrNotificationEvent {
    @Id
    private String id;
    private String eventType;
    private String redactedMessage;
    private String status = "PENDING";
    private Instant createdAtUtc = Instant.now();
}
