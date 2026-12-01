package com.hospital.backend.dto.procurement;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class PurchaseOrderItemDTO {

    private String lineItemId;

    @NotBlank(message = "Medicine ID is required")
    private String medicineId;

    private String medicineCode;

    private String medicineName;

    private String unit;

    @NotNull(message = "Ordered quantity is required")
    @DecimalMin(value = "0.01", message = "Ordered quantity must be greater than zero")
    private Double orderedQuantity;

    private Double receivedQuantity;

    private Double remainingQuantity;

    @NotNull(message = "Agreed unit cost is required")
    @DecimalMin(value = "0.00", message = "Agreed unit cost must not be negative")
    private BigDecimal agreedUnitCost;

    private BigDecimal discountPercent;

    private BigDecimal taxPercent;

    private BigDecimal lineSubtotal;

    private BigDecimal lineTaxAmount;

    private BigDecimal lineTotal;

    private Instant expectedDeliveryDate;
}
