package com.hospital.backend.service;

import com.hospital.backend.model.IcuDisposition;

public interface IcuDispositionService {
    IcuDisposition approveTransferOrDischarge(String encounterId, String dispositionType, String destinationRefId, String idempotencyKey, String clinicianId);
}
