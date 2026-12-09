package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import com.hospital.backend.repository.portal.PortalContactPreferenceRepository;
import com.hospital.backend.service.portal.PortalContactVerificationService;
import com.hospital.backend.service.portal.PortalNotificationOutboxService;
import org.junit.jupiter.api.Test;

class PortalNotificationOutboxServiceTest {

    @Test
    void enforcesIdempotencyAndFailsClosedWhenChannelNotConfigured() {
        PortalContactVerificationService contactService =
                new PortalContactVerificationService(mock(PortalContactPreferenceRepository.class));
        PortalNotificationOutboxService outbox = new PortalNotificationOutboxService(contactService);

        assertThrows(IllegalStateException.class,
                () -> outbox.dispatchNotification("pat-1", "EMAIL", "key-1"));
        assertFalse(outbox.dispatchNotification("pat-1", "EMAIL", "key-1"));
    }
}
