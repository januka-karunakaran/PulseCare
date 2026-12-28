package com.hospital.backend.service.interop;

import com.hospital.backend.dto.interop.ConfigureEndpointRequest;
import com.hospital.backend.enums.interop.InteropIntegrationStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.interop.IntegrationEndpoint;
import com.hospital.backend.repository.interop.ExternalSystemRegistrationRepository;
import com.hospital.backend.repository.interop.IntegrationEndpointRepository;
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
class IntegrationEndpointServiceTest {

    @Mock
    private IntegrationEndpointRepository endpointRepository;
    @Mock
    private ExternalSystemRegistrationRepository systemRepository;
    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private IntegrationEndpointService service;

    @Test
    void configureEndpoint_requiresHttpsInProduction() {
        when(systemRepository.existsById("sys-1")).thenReturn(true);
        assertThrows(BadRequestException.class, () -> service.configureEndpoint(ConfigureEndpointRequest.builder()
                .systemId("sys-1").endpointName("Prod FHIR").baseUrl("http://insecure.local/fhir")
                .environment("PRODUCTION").build()));
    }

    @Test
    void configureEndpoint_defaultsToNotConfigured() {
        when(systemRepository.existsById("sys-1")).thenReturn(true);
        when(endpointRepository.save(any(IntegrationEndpoint.class))).thenAnswer(inv -> inv.getArgument(0));

        IntegrationEndpoint ep = service.configureEndpoint(ConfigureEndpointRequest.builder()
                .systemId("sys-1").endpointName("Prod FHIR").baseUrl("https://partner.hospital.org/fhir")
                .environment("PRODUCTION").build());
        assertEquals(InteropIntegrationStatus.NOT_CONFIGURED, ep.getStatus());
        assertEquals("NOT_CONFIGURED", ep.getLastHealthStatus());
    }
}
