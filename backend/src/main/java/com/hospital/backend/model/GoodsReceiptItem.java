package com.hospital.backend.model;

import com.hospital.backend.enums.InspectionOutcome;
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
public class GoodsReceiptItem {

    private String lineItemId;

    private String medicineId;

    private String medicineCode;

    private String medicineName;

    private String unit;

    private Double orderedQuantity;

    private Double receivedQuantity;

    private Double acceptedQuantity;

    private Double rejectedQuantity;

    private BigDecimal unitCost;

    private BigDecimal totalCost;

    private String batchNumber;

    private Instant manufactureDate;

    private Instant expiryDate;

    private InspectionOutcome inspectionOutcome;

    private String rejectionReason;

    private String batchId;
}
