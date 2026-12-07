package com.hospital.backend.dto.bloodbank;

public record BloodBankAnalyticsSummaryDTO(
    long totalUnits,
    long availableUnits,
    long quarantinedUnits,
    String availabilityRateStatus,
    Double availabilityRatePercent
) {}
