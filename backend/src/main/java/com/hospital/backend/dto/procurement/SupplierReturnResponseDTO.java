package com.hospital.backend.dto.procurement;

import com.hospital.backend.enums.SupplierReturnStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupplierReturnResponseDTO {

    private String id;
    private String returnNumber;
    private String supplierId;
    private String supplierName;
    private String purchaseOrderId;
    private String grnId;
    private SupplierReturnStatus status;
    private List<SupplierReturnItemDTO> items;
    private BigDecimal totalAmount;
    private String creditNoteReference;
    private String returnReason;
    private String returnedByUserId;
    private Instant returnedAt;
    private Instant dispatchedAt;
    private Instant completedAt;
    private Instant createdAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SupplierReturnItemDTO {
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
}
