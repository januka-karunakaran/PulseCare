package com.hospital.backend.service;

import com.hospital.backend.model.IcuConsumableUsage;

import java.time.LocalDate;

public interface IcuConsumableService {
    IcuConsumableUsage recordUsage(String encounterId, String itemCode, String batchLot, int quantity,
                                   LocalDate expiryDate, boolean recalled, String idempotencyKey, String actorId);
}
