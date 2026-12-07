package com.hospital.backend.service;

import com.hospital.backend.model.IcuChargeRecord;

import java.math.BigDecimal;

public interface IcuBillingService {
    IcuChargeRecord captureCharge(String encounterId, String patientId, String sourceEventKey,
                                  String tariffCode, BigDecimal amount, String currency, String actorId);
}
