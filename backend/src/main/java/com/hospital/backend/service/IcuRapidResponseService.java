package com.hospital.backend.service;

import com.hospital.backend.model.IcuRapidResponseEvent;

public interface IcuRapidResponseService {
    IcuRapidResponseEvent initiate(String encounterId, String reason, String actorId);
    IcuRapidResponseEvent acknowledge(String eventId, String actorId);
}
