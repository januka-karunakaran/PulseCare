package com.hospital.backend.service;

import com.hospital.backend.model.RadiologyOrder;

public interface RadiologyOrderService {
    RadiologyOrder createOrder(String patientId, String encounterId, String siteId, String examCode,
                               String modalityType, String clinicalIndication, String idempotencyKey, String clinicianId);
    RadiologyOrder getOrderForActor(String orderId, String actorId, boolean isStaffOrAdmin);
    RadiologyOrder cancelOrder(String orderId, String reason, String actorId);
}
