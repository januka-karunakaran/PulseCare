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
public class SupplierReturnItem {

    private String medicineId;

    private String medicineCode;

    private String medicineName;

    private String batchId;

    private String batchNumber;

    private Double returnQuantity;

    private BigDecimal unitCost;

    private BigDecimal totalAmount;

    private String reason;
}
