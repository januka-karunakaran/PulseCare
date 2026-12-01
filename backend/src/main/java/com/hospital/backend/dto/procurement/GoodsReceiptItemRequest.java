package com.hospital.backend.dto.procurement;

import com.hospital.backend.enums.InspectionOutcome;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GoodsReceiptItemRequest {

    @NotBlank(message = "PO line item ID is required")
    private String lineItemId;

    @NotBlank(message = "Medicine ID is required")
    private String medicineId;

    @NotNull(message = "Received quantity is required")
    @DecimalMin(value = "0.01", message = "Received quantity must be greater than zero")
    private Double receivedQuantity;

    private Double acceptedQuantity;

    private Double rejectedQuantity;

    @NotBlank(message = "Batch number is required")
    private String batchNumber;

    private Instant manufactureDate;

    @NotNull(message = "Expiry date is required")
    private Instant expiryDate;

    private InspectionOutcome inspectionOutcome;

    private String rejectionReason;

    private String storageLocation;
}
