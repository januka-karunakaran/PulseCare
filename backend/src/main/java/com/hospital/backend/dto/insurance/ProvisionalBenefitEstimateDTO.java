package com.hospital.backend.dto.insurance;

import java.math.BigDecimal;

public record ProvisionalBenefitEstimateDTO(
    BigDecimal estimatedPayerShare,
    BigDecimal estimatedPatientShare,
    String currency,
    String label
) {}
