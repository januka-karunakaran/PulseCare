package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hospital.backend.service.portal.PortalNotificationTemplateService;
import org.junit.jupiter.api.Test;

class PortalNotificationTemplateServiceTest {

    @Test
    void rendersPhiSafeTemplatesAndRedactsContactDetails() {
        PortalNotificationTemplateService service = new PortalNotificationTemplateService();
        String msg = service.renderPhiSafeTemplate("NEW_SECURE_MESSAGE", "Contact test@example.com");
        assertFalse(msg.contains("test@example.com"));
        assertTrue(msg.contains("[REDACTED_EMAIL]"));
    }
}
