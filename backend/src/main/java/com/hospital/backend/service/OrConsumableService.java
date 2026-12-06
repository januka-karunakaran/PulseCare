package com.hospital.backend.service;

import com.hospital.backend.model.OrConsumableUsage;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface OrConsumableService {
    OrConsumableUsage recordUsage(String caseId, String itemCode, String batchLot, int quantity, String unit,
                                  BigDecimal unitCost, LocalDate expiryDate, boolean quarantinedOrRecalled,
                                  String idempotencyKey, String actorId);
}
