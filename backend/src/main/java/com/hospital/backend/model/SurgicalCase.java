package com.hospital.backend.model;

import com.hospital.backend.enums.SurgicalCaseStatus;
import com.hospital.backend.enums.SurgicalUrgency;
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
@Document(collection = "surgical_cases")
public class SurgicalCase {
    @Id
    private String id;

    @Indexed(unique = true)
    private String caseNumber;

    @Indexed(unique = true, sparse = true)
    private String idempotencyKey;

    @Indexed
    private String patientId;
    private String encounterId;
    private String procedureCode;
    private String procedureName;
    private SurgicalUrgency urgency;
    private String siteOrLaterality;
    private String requestorId;
    private String primarySurgeonId;
    private Instant plannedStartAt;
    private Instant plannedEndAt;
    private SurgicalCaseStatus status;
    private String cancellationReason;

    @Version
    private Long version;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;
}
