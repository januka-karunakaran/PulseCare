package com.hospital.backend.dto.supplychain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReorderSuggestionDTO {
    private String itemId;
    private String sku;
    private String locationId;
    private BigDecimal onHandQuantity;
    private BigDecimal reservedQuantity;
    private BigDecimal availableQuantity;
    private BigDecimal reorderLevel;
    private BigDecimal suggestedOrderQuantity;
    private Integer supplierLeadTimeDays;
    @Builder.Default
    private boolean approvedPurchaseRequest = false;
    private String basisNote;
}
