package com.hospital.backend.dto.procurement;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateSupplierReturnRequest {

    @NotBlank(message = "Supplier ID is required")
    private String supplierId;

    private String purchaseOrderId;

    private String grnId;

    @NotBlank(message = "Return reason is required")
    private String returnReason;

    private String creditNoteReference;

    @NotEmpty(message = "Must specify at least one return item")
    private List<SupplierReturnItemRequest> items;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SupplierReturnItemRequest {
        @NotBlank(message = "Batch ID is required")
        private String batchId;

        @NotNull(message = "Return quantity is required")
        @DecimalMin(value = "0.01", message = "Return quantity must be greater than zero")
        private Double returnQuantity;

        private String reason;
    }
}
