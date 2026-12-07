package com.hospital.backend.service;

import com.hospital.backend.model.IcuLineDrainEvent;

public interface IcuLineDrainService {
    IcuLineDrainEvent recordEvent(String encounterId, String deviceType, String siteStatus, String status, String actorId);
}
