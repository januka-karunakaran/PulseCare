package com.hospital.backend.model.interop;

import com.hospital.backend.enums.interop.ExternalOrganizationType;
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

@Document(collection = "interop_organizations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExternalHealthcareOrganization {

    @Id
    private String id;

    @Indexed(unique = true)
    private String organizationCode;

    private String name;

    private ExternalOrganizationType organizationType;

    private String identifierSystem;

    private String externalIdentifier;

    private String country;

    private String contactEmail;

    private InteropIntegrationStatus status;

    private String registeredByUserId;

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;
}
