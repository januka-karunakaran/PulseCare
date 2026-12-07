package com.hospital.backend.service;

import com.hospital.backend.model.IcuNotificationEvent;

public interface IcuNotificationService {
    IcuNotificationEvent enqueueRedacted(String encounterId, String eventType, String sourceEventKey, String rawMessage);
}
