package com.hospital.backend.service.interop.hl7;

import com.hospital.backend.dto.interop.Hl7GatewayStatusDto;
import com.hospital.backend.enums.interop.Hl7ProviderStatus;
import com.hospital.backend.exception.BadRequestException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UnconfiguredHl7TransportGateway implements Hl7TransportGateway {

    public static final String SUPPORTED_VERSION = "2.5.1";
    public static final List<String> SUPPORTED_PROFILES = List.of("ADT^A01", "ORM^O01", "ORU^R01");

    @Override
    public Hl7GatewayStatusDto getStatus() {
        return Hl7GatewayStatusDto.builder()
                .status(Hl7ProviderStatus.NOT_CONFIGURED)
                .configured(false)
                .supportedHl7Version(SUPPORTED_VERSION)
                .supportedMessageProfiles(SUPPORTED_PROFILES)
                .message("No external HL7 MLLP/TLS transport endpoint is configured in this environment.")
                .build();
    }

    @Override
    public boolean transmitMessage(String endpointId, String rawHl7Payload) {
        throw new BadRequestException("HL7 transport gateway is NOT_CONFIGURED; message not transmitted.");
    }
}
