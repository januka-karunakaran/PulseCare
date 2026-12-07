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
@Document(collection = "ed_consult_requests")
public class EdConsultRequest {
    @Id
    private String id;
    @Indexed
    private String visitId;
    private String specialty;
    private String reason;
    private String status; // REQUESTED, ACCEPTED, DECLINED, COMPLETED
    private String requestedBy;
    private String responderId;
    private Instant requestedAt;
    private Instant respondedAt;
}
