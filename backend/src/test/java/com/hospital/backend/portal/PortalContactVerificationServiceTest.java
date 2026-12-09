package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import com.hospital.backend.repository.portal.PortalContactPreferenceRepository;
import com.hospital.backend.service.portal.PortalContactVerificationService;
import org.junit.jupiter.api.Test;

class PortalContactVerificationServiceTest {

    @Test
    void outboundDispatchFailsClosedWhenNotConfigured() {
        PortalContactPreferenceRepository repo = mock(PortalContactPreferenceRepository.class);
        PortalContactVerificationService service = new PortalContactVerificationService(repo);
        assertEquals("NOT_CONFIGURED", service.getOutboundChannelStatus());
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> service.assertCanDispatchOutbound("pat-1", "SMS"));
        assertTrue(ex.getMessage().contains("NOT_CONFIGURED"));
    }
}
