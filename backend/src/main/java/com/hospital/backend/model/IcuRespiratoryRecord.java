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
@Document(collection = "icu_respiratory_records")
public class IcuRespiratoryRecord {
    @Id
    private String id;
    @Indexed
    private String encounterId;
    private String supportMode; // ROOM_AIR, NASAL_CANNULA, NIV, INVASIVE_VENTILATION
    private String recordedSettings;
    private String dataSource; // MANUAL_NOT_LIVE
    private String documentedBy;
    private Instant documentedAt;
}
