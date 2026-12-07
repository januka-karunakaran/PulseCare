package com.hospital.management.dto.radiology;

public record RadiologyAnalyticsSummaryDTO(
    long totalOrders,
    long completedOrders,
    String completionRateStatus,
    Double completionRatePercent
) {}
