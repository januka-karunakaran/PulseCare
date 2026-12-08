package com.hospital.backend.dto.insurance;

public record ClaimsAnalyticsSummaryDTO(
    long totalClaims,
    long cleanClaims,
    String cleanClaimRateStatus,
    Double cleanClaimRatePercent
) {}
