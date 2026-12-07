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
@Document(collection = "ed_departure_exceptions")
public class EdDepartureException {
    @Id
    private String id;
    @Indexed(unique = true)
    private String visitId;
    private String exceptionType; // LWBS, AMA_REFUSAL, DOA, CANCELLED
    private String reason;
    private String signedBy;
    private Instant recordedAt;
}
