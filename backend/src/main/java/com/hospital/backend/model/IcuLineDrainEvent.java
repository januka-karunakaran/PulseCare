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
@Document(collection = "icu_line_drain_events")
public class IcuLineDrainEvent {
    @Id
    private String id;
    @Indexed
    private String encounterId;
    private String deviceType; // CENTRAL_LINE, ARTERIAL_LINE, CHEST_DRAIN, FOLEY
    private String siteStatus;
    private String status; // PLACED, REMOVED
    private String documentedBy;
    private Instant occurredAt;
}
