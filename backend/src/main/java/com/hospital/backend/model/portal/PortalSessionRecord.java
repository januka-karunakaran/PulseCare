package com.hospital.backend.model.portal;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "portal_session_records")
public class PortalSessionRecord {
    @Id
    private String id;
    @Indexed
    private String principalId;
    private String deviceLabel;
    private String maskedIp;
    @Builder.Default
    private boolean revoked = false;
    private Instant lastStepUpAt;
    private Instant expiresAt;
    private Instant createdAt;
}
