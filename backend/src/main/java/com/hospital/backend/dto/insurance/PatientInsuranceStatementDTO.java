package com.hospital.backend.dto.insurance;

import java.math.BigDecimal;

public record PatientInsuranceStatementDTO(
    String invoiceId,
    BigDecimal payerAdjudicated,
    BigDecimal patientResponsibility,
    String currency,
    String statementStatus
) {}
