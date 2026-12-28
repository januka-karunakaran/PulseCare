package com.hospital.backend.dto.interop;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InteropHealthSummaryDto {
    private long totalOrganizations;
    private long totalSystems;
    private long totalEndpoints;
    private long totalTransactions;
    private long processedTransactions;
    private long failedOrRejectedTransactions;
    private long activeDeadLetters;
    private String hl7GatewayStatus;
    private String terminologyGatewayStatus;
}
