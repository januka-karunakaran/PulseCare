package com.hospital.backend.service.insurance;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Service
public class ClaimArProjectionService {

    public Map<String, BigDecimal> projectReceivables(BigDecimal invoiceTotal, BigDecimal payerAdjudicated, BigDecimal patientResponsibility) {
        if (payerAdjudicated.add(patientResponsibility).compareTo(invoiceTotal) > 0) {
            throw new IllegalStateException("A/R projection cannot exceed authoritative invoice total");
        }
        return Map.of("PAYER_AR", payerAdjudicated, "PATIENT_AR", patientResponsibility);
    }
}
