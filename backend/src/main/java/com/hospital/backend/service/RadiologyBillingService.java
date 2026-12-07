package com.hospital.backend.service;

import com.hospital.backend.model.RadiologyChargeRecord;

import java.math.BigDecimal;

public interface RadiologyBillingService {
    RadiologyChargeRecord captureCharge(String orderId, String patientId, String sourceEventKey,
                                        String billingCode, BigDecimal amount, String currency, String actorId);
}
