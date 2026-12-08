package com.hospital.backend.dto.transport;

public record TransportAnalyticsSummaryDTO(
    long totalDispatches,
    long completedDispatches,
    String completionRateStatus,
    Double completionRatePercent
) {}
