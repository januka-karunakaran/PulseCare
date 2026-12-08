package com.hospital.backend.model.transport;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "transport_manual_locations")
public class ManualLocationReport {
    @Id
    private String id;
    private String dispatchNumber;
    private String locationText;
    private Double latitude;
    private Double longitude;
    private String source = "MANUAL_NOT_LIVE";
    private Instant observedAtUtc;
    private Instant recordedAtUtc = Instant.now();
    private boolean stale = false;
}
