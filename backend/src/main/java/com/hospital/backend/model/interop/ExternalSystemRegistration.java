package com.hospital.backend.model.interop;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.hospital.backend.enums.interop.InteropIntegrationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "interop_systems")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExternalSystemRegistration {

    @Id
    private String id;

    @Indexed(unique = true)
    private String systemCode;

    private String organizationId;

    private String systemName;

    @Builder.Default
    private List<String> supportedStandards = new ArrayList<>(); // FHIR_R4, HL7_V2

    @Builder.Default
    private List<String> capabilities = new ArrayList<>(); // PATIENT_MATCH, LAB_RESULT_IMPORT, etc.

    private String authMode; // OAUTH2_CLIENT_CREDENTIALS, MTLS, API_KEY_HASHED, NONE

    @JsonIgnore
    private String credentialHash;

    private InteropIntegrationStatus status;

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;
}
