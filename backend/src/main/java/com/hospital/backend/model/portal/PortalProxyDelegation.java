package com.hospital.backend.model.portal;

import java.time.Instant;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "portal_proxy_delegations")
@CompoundIndex(name = "idx_proxy_patient", def = "{'proxyPrincipalId': 1, 'patientId': 1}")
public class PortalProxyDelegation {
    @Id
    private String id;
    private String proxyPrincipalId;
    private String patientId;
    private String relationshipType;
    private Set<String> scopes;
    private String legalEvidenceRef;
    @Builder.Default
    private String status = "PENDING_REVIEW";
    private Instant expiresAt;
    private Instant revokedAt;
    private Instant createdAt;
}
