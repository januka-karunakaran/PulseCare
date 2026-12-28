package com.hospital.backend.service.interop;

import com.hospital.backend.enums.interop.InteropIntegrationStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.interop.ExternalSystemRegistration;
import com.hospital.backend.repository.interop.ExternalSystemRegistrationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InteropRequestSecurityServiceTest {

    @Mock private ExternalSystemRegistrationRepository systemRepository;
    @InjectMocks private InteropRequestSecurityService service;

    @Test
    void validatePayloadSize_rejectsOversizedPayload() {
        String huge = "A".repeat(InteropRequestSecurityService.MAX_PAYLOAD_BYTES + 10);
        assertThrows(BadRequestException.class, () -> service.validatePayloadSize(huge));
    }

    @Test
    void authenticateExternalSystem_verifiesActiveAndConstantTimeHash() {
        String hash = InteropRequestSecurityService.sha256Hex("synthetic-test-secret");
        ExternalSystemRegistration sys = ExternalSystemRegistration.builder()
                .systemCode("EXT-1").status(InteropIntegrationStatus.ACTIVE).credentialHash(hash).build();
        when(systemRepository.findBySystemCode("EXT-1")).thenReturn(Optional.of(sys));

        assertEquals("EXT-1", service.authenticateExternalSystem("ext-1", "synthetic-test-secret").getSystemCode());
        assertThrows(AccessDeniedException.class, () -> service.authenticateExternalSystem("ext-1", "wrong-secret"));
    }
}
