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
@Document(collection = "ed_mar_records")
public class EdMarRecord {
    @Id
    private String id;
    @Indexed
    private String visitId;
    private String orderId;
    private String patientId;
    private String outcome; // ADMINISTERED, REFUSED, OMITTED
    @Indexed(unique = true)
    private String idempotencyKey;
    private String administeredBy;
    private Instant administeredAt;
}
