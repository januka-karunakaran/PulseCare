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
@Document(collection = "icu_family_communications")
public class IcuFamilyCommunication {
    @Id
    private String id;
    @Indexed
    private String encounterId;
    private boolean consentVerified;
    private String recipientRelationship;
    private String summaryNote;
    private String communicatedBy;
    private Instant communicatedAt;
}
