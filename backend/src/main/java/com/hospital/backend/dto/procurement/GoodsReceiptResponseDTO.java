package com.hospital.backend.dto.procurement;

import com.hospital.backend.enums.GoodsReceiptStatus;
import com.hospital.backend.enums.InspectionOutcome;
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
public class GoodsReceiptResponseDTO {

    private String id;
    private String grnNumber;
    private String purchaseOrderId;
    private String poNumber;
    private String supplierId;
    private String supplierName;
    private String deliveryNoteNumber;
    private String invoiceReference;
    private GoodsReceiptStatus status;
    private List<GoodsReceiptItemDTO> items;
    private Double totalReceivedQuantity;
    private Double totalAcceptedQuantity;
    private BigDecimal totalCost;
    private Instant receivedAt;
    private String receivedByUserId;
    private String receivedByUserName;
    private String idempotencyKey;
    private String notes;
    private Instant createdAt;
    private Long version;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class GoodsReceiptItemDTO {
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
}
