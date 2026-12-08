package com.hospital.backend.model.transport;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "transport_ed_prearrival_alerts")
public class EdPreArrivalAlert {
    @Id
    private String id;
    private String dispatchNumber;
    private String receivingEdSite;
    private String sanitizedSummary;
    private String acknowledgedBy;
    private String status = "SENT";
    private Instant sentAtUtc = Instant.now();
}
