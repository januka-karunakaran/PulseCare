package com.hospital.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchaseOrderItem {

    private String lineItemId;

    private String medicineId;

    private String medicineCode;

    private String medicineName;

    private String unit;

    private Double orderedQuantity;

    private Double receivedQuantity;

    private Double remainingQuantity;

    private BigDecimal agreedUnitCost;

    @Builder.Default
    private BigDecimal discountPercent = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal taxPercent = BigDecimal.ZERO;

    private BigDecimal lineSubtotal;

    private BigDecimal lineTaxAmount;

    private BigDecimal lineTotal;

    private Instant expectedDeliveryDate;
}
