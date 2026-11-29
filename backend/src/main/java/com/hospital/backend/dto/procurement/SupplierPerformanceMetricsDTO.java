package com.hospital.backend.dto.procurement;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplierPerformanceMetricsDTO {
    private String supplierId;
    private String supplierName;
    private long totalPurchaseOrders;
    private long completedPurchaseOrders;
    private BigDecimal totalSpend;
    private double fulfillmentRatePercentage;
    private long returnIncidentsCount;
    private long recallIncidentsCount;
}
