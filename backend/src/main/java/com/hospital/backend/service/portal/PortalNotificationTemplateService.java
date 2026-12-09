package com.hospital.backend.service.portal;

import com.hospital.backend.util.PhiRedactionUtil;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class PortalNotificationTemplateService {

    private static final Map<String, String> TEMPLATES = Map.of(
            "APPOINTMENT_REMINDER", "You have an upcoming hospital appointment. Sign in to the portal for details.",
            "NEW_RELEASED_DOCUMENT", "A new clinical document has been released to your portal.",
            "NEW_SECURE_MESSAGE", "You have a new secure message from your care team."
    );

    public String renderPhiSafeTemplate(String templateKey, String optionalNote) {
        String base = TEMPLATES.getOrDefault(templateKey, "You have a new portal notification.");
        if (optionalNote == null || optionalNote.isBlank()) {
            return base;
        }
        return base + " " + PhiRedactionUtil.redact(optionalNote);
    }
}
