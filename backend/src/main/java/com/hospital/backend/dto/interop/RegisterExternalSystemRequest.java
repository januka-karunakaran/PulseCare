package com.hospital.backend.dto.interop;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterExternalSystemRequest {

    @NotBlank(message = "System code is required")
    private String systemCode;

    @NotBlank(message = "Organization ID is required")
    private String organizationId;

    @NotBlank(message = "System name is required")
    private String systemName;

    private List<String> supportedStandards;
    private List<String> capabilities;
    private String authMode;
}
