package com.hospital.backend.model;

import com.hospital.backend.enums.CredentialVerificationStatus;
import com.hospital.backend.enums.SurgicalTeamRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "surgical_team_assignments")
@CompoundIndex(name = "idx_surgical_team_staff_window", def = "{'staffId': 1, 'active': 1, 'startAt': 1, 'endAt': 1}")
public class SurgicalTeamAssignment {
    @Id
    private String id;
    private String caseId;
    private String staffId;
    private SurgicalTeamRole role;
    private CredentialVerificationStatus credentialStatus;
    private String verifiedBy;
    private Instant verifiedAt;
    private Instant startAt;
    private Instant endAt;
    private boolean active;

    @Version
    private Long version;

    private String assignedBy;
    private Instant assignedAt;
}
