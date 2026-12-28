package com.hospital.backend.service.interop;

import com.hospital.backend.dto.interop.RegisterExternalOrganizationRequest;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.interop.InteropIntegrationStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.User;
import com.hospital.backend.model.interop.ExternalHealthcareOrganization;
import com.hospital.backend.repository.interop.ExternalHealthcareOrganizationRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExternalOrganizationService {

    private final ExternalHealthcareOrganizationRepository repository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    public ExternalHealthcareOrganization register(RegisterExternalOrganizationRequest request) {
        String code = request.getOrganizationCode().trim().toUpperCase();
        if (repository.existsByOrganizationCode(code)) {
            throw new BadRequestException("Organization code already exists: " + code);
        }
        User actor = authz.getCurrentUser();
        Instant now = Instant.now();
        ExternalHealthcareOrganization saved = repository.save(ExternalHealthcareOrganization.builder()
                .organizationCode(code)
                .name(request.getName().trim())
                .organizationType(request.getOrganizationType())
                .identifierSystem(request.getIdentifierSystem())
                .externalIdentifier(request.getExternalIdentifier())
                .country(request.getCountry())
                .contactEmail(request.getContactEmail())
                .status(InteropIntegrationStatus.PENDING_VERIFICATION)
                .registeredByUserId(actor.getId())
                .createdAt(now)
                .updatedAt(now)
                .build());
        auditService.audit(null, "ExternalHealthcareOrganization", saved.getId(),
                ClinicalAuditAction.INTEROP_ORG_REGISTERED, "SUCCESS", null,
                "Registered external org " + code);
        return saved;
    }

    public ExternalHealthcareOrganization updateStatus(String id, InteropIntegrationStatus status) {
        ExternalHealthcareOrganization org = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("External organization not found: " + id));
        org.setStatus(status);
        org.setUpdatedAt(Instant.now());
        return repository.save(org);
    }

    public List<ExternalHealthcareOrganization> listAll() {
        return repository.findAll();
    }
}
