package com.hospital.backend.dto.procurement;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReorderRecommendationDTO {

    private String medicineId;
    private String medicineCode;
    private String genericName;
    private String brandName;
    private String dispensingUnit;
    private Double currentStock;
    private Double reorderLevel;
    private Double suggestedOrderQuantity;
    private BigDecimal estimatedUnitCost;
    private String urgency;
}
