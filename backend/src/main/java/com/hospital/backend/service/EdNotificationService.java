package com.hospital.backend.service;

import com.hospital.backend.model.EdNotificationEvent;

public interface EdNotificationService {
    EdNotificationEvent enqueueRedacted(String visitId, String eventType, String sourceEventKey, String rawMessage);
}
