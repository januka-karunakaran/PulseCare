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
@Document(collection = "ed_arrival_registrations")
public class EdArrivalRegistration {
    @Id
    private String id;
    @Indexed(unique = true)
    private String visitId;
    private String arrivalMode; // WALK_IN, AMBULANCE, REFERRAL
    private String identityVerificationStatus; // VERIFIED, UNIDENTIFIED_UNKNOWN, RECONCILED
    @Indexed(unique = true, sparse = true)
    private String idempotencyKey;
    private Instant arrivedAt;
    private Instant registeredAt;
    private String registeredBy;
    private String reconciledBy;
    private Instant reconciledAt;
}
