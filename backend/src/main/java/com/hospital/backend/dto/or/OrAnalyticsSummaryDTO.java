package com.hospital.backend.dto.or;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrAnalyticsSummaryDTO {
    private long totalCases;
    private long cancelledCases;
    private BigDecimal cancellationRate;
    private String dataStatus; // COMPLETE, UNAVAILABLE
}
