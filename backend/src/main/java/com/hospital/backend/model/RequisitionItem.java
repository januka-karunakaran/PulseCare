package com.hospital.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RequisitionItem {

    private String medicineId;

    private String medicineCode;

    private String medicineName;

    private String unit;

    private Double requestedQuantity;

    private Double approvedQuantity;

    private BigDecimal estimatedUnitCost;

    private BigDecimal totalEstimatedCost;

    private String suggestedSupplierId;

    private String notes;
}
