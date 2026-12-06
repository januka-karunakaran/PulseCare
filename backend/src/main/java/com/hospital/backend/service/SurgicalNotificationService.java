package com.hospital.backend.service;

import com.hospital.backend.model.SurgicalNotificationEvent;

public interface SurgicalNotificationService {
    SurgicalNotificationEvent enqueueRedactedNotification(String caseId, String eventType, String sourceEventKey, String rawMessage);
}
