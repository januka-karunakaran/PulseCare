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
@Document(collection = "icu_observations")
public class IcuObservation {
    @Id
    private String id;
    @Indexed
    private String encounterId;
    private String patientId;
    private String metricCode;
    private String value;
    private String unit;
    private String dataSource; // MANUAL_NOT_LIVE
    private Instant collectedAt;
    private Instant enteredAt;
    private String enteredBy;
}
