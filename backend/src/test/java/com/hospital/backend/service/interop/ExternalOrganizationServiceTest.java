package com.hospital.backend.service.interop;

import com.hospital.backend.dto.interop.RegisterExternalOrganizationRequest;
import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.interop.ExternalOrganizationType;
import com.hospital.backend.enums.interop.InteropIntegrationStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.User;
import com.hospital.backend.model.interop.ExternalHealthcareOrganization;
import com.hospital.backend.repository.interop.ExternalHealthcareOrganizationRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExternalOrganizationServiceTest {

    @Mock
    private ExternalHealthcareOrganizationRepository repository;
    @Mock
    private AuthorizationService authz;
    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private ExternalOrganizationService service;

    @Test
    void register_startsPendingVerificationAndRejectsDuplicates() {
        when(authz.getCurrentUser()).thenReturn(User.builder().id("admin-1").role(Role.ADMIN).build());
        when(repository.existsByOrganizationCode("HOSP-EXT-1")).thenReturn(false);
        when(repository.save(any(ExternalHealthcareOrganization.class))).thenAnswer(inv -> inv.getArgument(0));

        ExternalHealthcareOrganization org = service.register(RegisterExternalOrganizationRequest.builder()
                .organizationCode("hosp-ext-1")
                .name("Colombo Partner Hospital")
                .organizationType(ExternalOrganizationType.HOSPITAL)
                .build());

        assertEquals("HOSP-EXT-1", org.getOrganizationCode());
        assertEquals(InteropIntegrationStatus.PENDING_VERIFICATION, org.getStatus());

        when(repository.existsByOrganizationCode("HOSP-EXT-1")).thenReturn(true);
        assertThrows(BadRequestException.class, () -> service.register(RegisterExternalOrganizationRequest.builder()
                .organizationCode("HOSP-EXT-1")
                .name("Duplicate")
                .organizationType(ExternalOrganizationType.HOSPITAL)
                .build()));
    }
}
