package com.hospital.backend.service;

import com.hospital.backend.model.EdDiagnosticOrder;

public interface EdDiagnosticOrderService {
    EdDiagnosticOrder placeOrder(String visitId, String patientId, String orderType, String testCode, String idempotencyKey, String actorId);
}
