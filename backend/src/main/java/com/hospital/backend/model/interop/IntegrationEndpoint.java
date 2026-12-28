package com.hospital.backend.model.interop;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.hospital.backend.enums.interop.InteropIntegrationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "interop_endpoints")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "interop_ep_sys_env_idx", def = "{'systemId': 1, 'environment': 1}")
})
public class IntegrationEndpoint {

    @Id
    private String id;

    private String systemId;

    private String endpointName;

    private String baseUrl;

    private String environment; // SANDBOX, STAGING, PRODUCTION

    private String protocol; // FHIR_R4_REST, HL7_MLLP_TLS

    @Builder.Default
    private List<String> capabilities = new ArrayList<>();

    private InteropIntegrationStatus status;

    @JsonIgnore
    private String encryptedSecretRef;

    private String lastHealthStatus; // UNKNOWN, HEALTHY, UNREACHABLE, NOT_CONFIGURED

    private Instant lastHealthCheckAt;

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;
}
