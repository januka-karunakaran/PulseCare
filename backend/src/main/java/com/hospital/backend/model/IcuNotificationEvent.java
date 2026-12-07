package com.hospital.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "icu_notification_outbox")
public class IcuNotificationEvent {
    @Id
    private String id;
    @Indexed
    private String encounterId;
    private String eventType;
    @Indexed(unique = true)
    private String sourceEventKey;
    private String redactedMessage;
    private String status; // PENDING, SENT, DEAD_LETTER
    private Instant createdAt;
}
