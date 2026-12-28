package com.hospital.backend.service.interop;

import com.hospital.backend.dto.interop.ConfigureEndpointRequest;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.interop.InteropIntegrationStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.interop.IntegrationEndpoint;
import com.hospital.backend.repository.interop.ExternalSystemRegistrationRepository;
import com.hospital.backend.repository.interop.IntegrationEndpointRepository;
import com.hospital.backend.service.ClinicalAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IntegrationEndpointService {

    private final IntegrationEndpointRepository endpointRepository;
    private final ExternalSystemRegistrationRepository systemRepository;
    private final ClinicalAuditService auditService;

    public IntegrationEndpoint configureEndpoint(ConfigureEndpointRequest request) {
        if (!systemRepository.existsById(request.getSystemId())) {
            throw new ResourceNotFoundException("External system not found: " + request.getSystemId());
        }
        String url = request.getBaseUrl().trim();
        String env = request.getEnvironment() != null ? request.getEnvironment().trim().toUpperCase() : "SANDBOX";
        if (!url.startsWith("https://") && ("PRODUCTION".equals(env) || "STAGING".equals(env))) {
            throw new BadRequestException("HTTPS is required for PRODUCTION and STAGING integration endpoints");
        }
        Instant now = Instant.now();
        IntegrationEndpoint saved = endpointRepository.save(IntegrationEndpoint.builder()
                .systemId(request.getSystemId())
                .endpointName(request.getEndpointName().trim())
                .baseUrl(url)
                .environment(env)
                .protocol(request.getProtocol() != null ? request.getProtocol().trim() : "FHIR_R4_REST")
                .capabilities(request.getCapabilities() != null ? request.getCapabilities() : List.of())
                .status(InteropIntegrationStatus.NOT_CONFIGURED)
                .lastHealthStatus("NOT_CONFIGURED")
                .createdAt(now)
                .updatedAt(now)
                .build());
        auditService.audit(null, "IntegrationEndpoint", saved.getId(),
                ClinicalAuditAction.INTEROP_ENDPOINT_CONFIGURED, "SUCCESS", null,
                "Configured endpoint " + saved.getEndpointName() + " (" + env + ")");
        return saved;
    }

    public IntegrationEndpoint recordHealthCheck(String endpointId, String healthStatus) {
        IntegrationEndpoint ep = endpointRepository.findById(endpointId)
                .orElseThrow(() -> new ResourceNotFoundException("Integration endpoint not found: " + endpointId));
        ep.setLastHealthStatus(healthStatus);
        ep.setLastHealthCheckAt(Instant.now());
        ep.setUpdatedAt(Instant.now());
        return endpointRepository.save(ep);
    }

    public List<IntegrationEndpoint> listAll() {
        return endpointRepository.findAll();
    }
}
