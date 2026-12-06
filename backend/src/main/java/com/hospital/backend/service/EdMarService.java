package com.hospital.backend.service;

import com.hospital.backend.model.EdMarRecord;

public interface EdMarService {
    EdMarRecord recordAdministration(String visitId, String orderId, String patientId, String outcome, String idempotencyKey, String actorId);
}
