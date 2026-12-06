package com.hospital.backend.service;

import com.hospital.backend.model.EdChargeRecord;

import java.math.BigDecimal;

public interface EdBillingService {
    EdChargeRecord captureCharge(String visitId, String patientId, String sourceEventKey,
                                 String tariffCode, BigDecimal amount, String currency, String actorId);
}
