package com.hospital.backend.service.interop;

import com.hospital.backend.dto.interop.RegisterExternalSystemRequest;
import com.hospital.backend.enums.interop.InteropIntegrationStatus;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.interop.ExternalSystemRegistration;
import com.hospital.backend.repository.interop.ExternalHealthcareOrganizationRepository;
import com.hospital.backend.repository.interop.ExternalSystemRegistrationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExternalSystemServiceTest {

    @Mock
    private ExternalSystemRegistrationRepository systemRepository;
    @Mock
    private ExternalHealthcareOrganizationRepository organizationRepository;

    @InjectMocks
    private ExternalSystemService service;

    @Test
    void registerSystem_requiresExistingOrganization() {
        when(organizationRepository.existsById("org-missing")).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> service.registerSystem(
                RegisterExternalSystemRequest.builder().systemCode("SYS1").organizationId("org-missing").systemName("EHR").build()));
    }

    @Test
    void registerSystem_registersWithStandards() {
        when(organizationRepository.existsById("org-1")).thenReturn(true);
        when(systemRepository.existsBySystemCode("SYS-1")).thenReturn(false);
        when(systemRepository.save(any(ExternalSystemRegistration.class))).thenAnswer(inv -> inv.getArgument(0));

        ExternalSystemRegistration reg = service.registerSystem(RegisterExternalSystemRequest.builder()
                .systemCode("sys-1").organizationId("org-1").systemName("Partner LIS")
                .supportedStandards(List.of("FHIR_R4", "HL7_V2")).build());
        assertEquals("SYS-1", reg.getSystemCode());
        assertEquals(InteropIntegrationStatus.PENDING_VERIFICATION, reg.getStatus());
    }
}
