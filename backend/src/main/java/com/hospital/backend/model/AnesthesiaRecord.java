package com.hospital.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "anesthesia_records")
public class AnesthesiaRecord {
    @Id
    private String id;
    @Indexed
    private String caseId;
    private String anesthetistId;
    private String techniqueCategory;
    private String dataSource; // Always MANUAL_NOT_LIVE unless verified device gateway exists
    private Instant startAt;
    private Instant endAt;
    private String notes;

    @Version
    private Long version;
    private String updatedBy;
    @LastModifiedDate
    private Instant updatedAt;
}
