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
public class ConfigureEndpointRequest {

    @NotBlank(message = "System ID is required")
    private String systemId;

    @NotBlank(message = "Endpoint name is required")
    private String endpointName;

    @NotBlank(message = "Base URL is required")
    private String baseUrl;

    private String environment;
    private String protocol;
    private List<String> capabilities;
}
