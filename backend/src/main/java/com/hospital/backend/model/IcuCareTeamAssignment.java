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
@Document(collection = "icu_care_team_assignments")
public class IcuCareTeamAssignment {
    @Id
    private String id;
    @Indexed
    private String encounterId;
    private String staffId;
    private String role; // INTENSIVIST, ICU_NURSE, RESPIRATORY_THERAPIST
    private String credentialStatus; // NOT_VERIFIED, VERIFIED
    private boolean active;
    private Instant assignedAt;
    private String assignedBy;
}
