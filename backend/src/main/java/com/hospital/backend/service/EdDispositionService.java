package com.hospital.backend.service;

import com.hospital.backend.model.EdDisposition;

public interface EdDispositionService {
    EdDisposition approveDisposition(String visitId, String dispositionType, String targetRefId, String idempotencyKey, String clinicianId);
}
