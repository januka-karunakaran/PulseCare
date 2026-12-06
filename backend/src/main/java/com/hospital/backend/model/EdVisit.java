package com.hospital.backend.model;

import com.hospital.backend.enums.EdVisitStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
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
@Document(collection = "ed_visits")
public class EdVisit {
    @Id
    private String id;
    @Indexed(unique = true)
    private String visitNumber;
    @Indexed(unique = true, sparse = true)
    private String idempotencyKey;
    private String siteId;
    @Indexed
    private String patientId;
    private String encounterId;
    private String arrivalSource;
    private String attendingClinicianId;
    private EdVisitStatus status;

    @Version
    private Long version;
    @CreatedDate
    private Instant createdAt;
    @LastModifiedDate
    private Instant updatedAt;
}
