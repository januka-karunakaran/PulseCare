package com.hospital.backend.dto.procurement;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchValuationDTO {
    private String batchId;
    private String batchNumber;
    private String medicineId;
    private Double quantityAvailable;
    private BigDecimal unitCost;
    private BigDecimal totalValuation;
    private Instant expiryDate;
    private String status;
    private String purchaseOrderId;
    private String grnId;
}
