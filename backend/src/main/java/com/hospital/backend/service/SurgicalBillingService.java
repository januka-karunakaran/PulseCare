package com.hospital.backend.service;

import com.hospital.backend.model.SurgicalChargeRecord;

import java.math.BigDecimal;
import java.util.List;

public interface SurgicalBillingService {
    SurgicalChargeRecord captureCharge(String caseId, String patientId, String sourceEventKey,
                                       String tariffCode, BigDecimal amount, String currency, String actorId);
    List<SurgicalChargeRecord> getCaseCharges(String caseId);
}
