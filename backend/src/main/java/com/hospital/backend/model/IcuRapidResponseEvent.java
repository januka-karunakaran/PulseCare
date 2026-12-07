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
@Document(collection = "icu_rapid_responses")
public class IcuRapidResponseEvent {
    @Id
    private String id;
    @Indexed
    private String encounterId;
    private String reason;
    private String initiatedBy;
    private Instant initiatedAt;
    private boolean acknowledged;
    private String acknowledgedBy;
    private Instant acknowledgedAt;
}
