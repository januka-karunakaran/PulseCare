package com.hospital.backend.model.transport;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "transport_requests")
public class TransportRequest {
    @Id
    private String id;

    @Indexed(unique = true)
    private String requestNumber;

    @Indexed
    private String patientId;

    private String category;
    private String requestedPriority;
    private String sourceLocation;
    private String destinationLocation;
    private String clinicalReason;
    private String status = "SUBMITTED";

    @Indexed(unique = true, sparse = true)
    private String idempotencyKey;
}
