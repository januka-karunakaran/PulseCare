package com.hospital.backend.service;

import com.hospital.backend.model.SurgicalExceptionEvent;

public interface SurgicalExceptionService {
    SurgicalExceptionEvent recordException(String caseId, String exceptionType, String policyReference,
                                           String reason, String idempotencyKey, String actorId);
}
