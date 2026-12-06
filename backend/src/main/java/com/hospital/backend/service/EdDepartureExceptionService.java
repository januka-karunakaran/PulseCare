package com.hospital.backend.service;

import com.hospital.backend.model.EdDepartureException;

public interface EdDepartureExceptionService {
    EdDepartureException recordException(String visitId, String exceptionType, String reason, String actorId);
}
