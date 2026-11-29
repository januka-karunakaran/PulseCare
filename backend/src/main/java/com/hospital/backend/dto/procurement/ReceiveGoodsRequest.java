package com.hospital.backend.dto.procurement;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReceiveGoodsRequest {

    @NotBlank(message = "Purchase Order ID is required")
    private String purchaseOrderId;

    private String deliveryNoteNumber;

    private String invoiceReference;

    @NotBlank(message = "Idempotency key is required")
    private String idempotencyKey;

    @NotEmpty(message = "Must receive at least one item")
    @Valid
    private List<GoodsReceiptItemRequest> items;

    private String notes;
}
