package com.hospital.backend.service;

import com.hospital.backend.model.RadiologyNotificationEvent;

public interface RadiologyNotificationService {
    RadiologyNotificationEvent enqueueRedacted(String orderId, String eventType, String sourceEventKey, String rawMessage);
}
