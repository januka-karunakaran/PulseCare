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
@Document(collection = "icu_referrals")
public class IcuReferral {
    @Id
    private String id;
    @Indexed
    private String patientId;
    private String encounterId;
    private String sourceUnit; // ED, WARD, OR_PACU
    private String diagnosisReference;
    @Indexed(unique = true, sparse = true)
    private String idempotencyKey;
    private String status; // REQUESTED, ACCEPTED, DECLINED
    private String requestedBy;
    private String acceptedBy;
    private Instant requestedAt;
    private Instant acceptedAt;
}
