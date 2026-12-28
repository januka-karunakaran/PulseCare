package com.hospital.backend.dto.interop;

import com.hospital.backend.enums.interop.ExternalOrganizationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterExternalOrganizationRequest {

    @NotBlank(message = "Organization code is required")
    private String organizationCode;

    @NotBlank(message = "Organization name is required")
    private String name;

    @NotNull(message = "Organization type is required")
    private ExternalOrganizationType organizationType;

    private String identifierSystem;
    private String externalIdentifier;
    private String country;
    private String contactEmail;
}
