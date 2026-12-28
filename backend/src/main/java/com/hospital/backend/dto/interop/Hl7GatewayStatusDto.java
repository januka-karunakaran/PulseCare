package com.hospital.backend.dto.interop;

import com.hospital.backend.enums.interop.Hl7ProviderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Hl7GatewayStatusDto {
    private Hl7ProviderStatus status;
    private boolean configured;
    private String supportedHl7Version;
    private List<String> supportedMessageProfiles;
    private String message;
}
