package com.hospital.backend.service.interop;

import com.hospital.backend.dto.interop.RegisterExternalSystemRequest;
import com.hospital.backend.enums.interop.InteropIntegrationStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.interop.ExternalSystemRegistration;
import com.hospital.backend.repository.interop.ExternalHealthcareOrganizationRepository;
import com.hospital.backend.repository.interop.ExternalSystemRegistrationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExternalSystemService {

    private final ExternalSystemRegistrationRepository systemRepository;
    private final ExternalHealthcareOrganizationRepository organizationRepository;

    public ExternalSystemRegistration registerSystem(RegisterExternalSystemRequest request) {
        if (!organizationRepository.existsById(request.getOrganizationId())) {
            throw new ResourceNotFoundException("External organization not found: " + request.getOrganizationId());
        }
        String code = request.getSystemCode().trim().toUpperCase();
        if (systemRepository.existsBySystemCode(code)) {
            throw new BadRequestException("System code already registered: " + code);
        }
        Instant now = Instant.now();
        return systemRepository.save(ExternalSystemRegistration.builder()
                .systemCode(code)
                .organizationId(request.getOrganizationId())
                .systemName(request.getSystemName().trim())
                .supportedStandards(request.getSupportedStandards() != null ? request.getSupportedStandards() : List.of("FHIR_R4"))
                .capabilities(request.getCapabilities() != null ? request.getCapabilities() : List.of())
                .authMode(request.getAuthMode() != null ? request.getAuthMode() : "MTLS")
                .status(InteropIntegrationStatus.PENDING_VERIFICATION)
                .createdAt(now)
                .updatedAt(now)
                .build());
    }

    public List<ExternalSystemRegistration> listSystems() {
        return systemRepository.findAll();
    }
}
