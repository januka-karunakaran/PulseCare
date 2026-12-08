package com.hospital.backend.model.transport;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "transport_crew_shifts")
public class TransportCrewShift {
    @Id
    private String id;
    private String staffId;
    private String stationCode;
    private Instant startUtc;
    private Instant endUtc;
    private String assignedDispatchId;
    private String status = "AVAILABLE";
}
