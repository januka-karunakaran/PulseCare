package com.hospital.backend.service;

import com.hospital.backend.model.EdArrivalRegistration;

public interface EdArrivalService {
    EdArrivalRegistration registerArrival(String visitId, String arrivalMode, boolean unidentified, String idempotencyKey, String actorId);
    EdArrivalRegistration reconcileIdentity(String visitId, String actorId);
}
