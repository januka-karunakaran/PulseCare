package com.hospital.backend.service.interop.hl7;

import com.hospital.backend.dto.interop.Hl7GatewayStatusDto;

public interface Hl7TransportGateway {
    Hl7GatewayStatusDto getStatus();
    boolean transmitMessage(String endpointId, String rawHl7Payload);
}
