package com.hospital.backend.model.transport;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "transport_journey_events")
public class TransportJourneyEvent {
    @Id
    private String id;
    private String dispatchNumber;
    private String milestone;
    private Instant observedAtUtc;
    private Instant recordedAtUtc = Instant.now();
    private String actorId;
    private boolean immutable = true;
}
