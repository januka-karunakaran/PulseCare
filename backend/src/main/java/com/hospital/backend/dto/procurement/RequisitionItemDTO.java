package com.hospital.backend.dto.procurement;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RequisitionItemDTO {

    @NotBlank(message = "Medicine ID is required")
    private String medicineId;

    private String medicineCode;

    private String medicineName;

    private String unit;

    @NotNull(message = "Requested quantity is required")
    @DecimalMin(value = "0.01", message = "Requested quantity must be greater than zero")
    private Double requestedQuantity;

    private Double approvedQuantity;

    private BigDecimal estimatedUnitCost;

    private BigDecimal totalEstimatedCost;

    private String suggestedSupplierId;

    private String notes;
}
