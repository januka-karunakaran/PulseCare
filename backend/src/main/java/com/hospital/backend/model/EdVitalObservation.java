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
@Document(collection = "ed_vital_observations")
public class EdVitalObservation {
    @Id
    private String id;
    @Indexed
    private String visitId;
    private String vitalType;
    private String value;
    private String unit;
    private String dataSource; // MANUAL_NOT_LIVE
    private Instant recordedAt;
    private Instant enteredAt;
    private String enteredBy;
}
