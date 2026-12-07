package com.hospital.backend.service;

import com.hospital.backend.model.IcuInfusionRecord;

public interface IcuInfusionService {
    IcuInfusionRecord recordInfusion(String encounterId, String orderId, String status, String idempotencyKey, String actorId);
}
