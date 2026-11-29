package com.hospital.backend.dto.procurement;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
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
public class CreatePurchaseOrderRequest {

    private String requisitionId;

    @NotBlank(message = "Supplier ID is required")
    private String supplierId;

    private String currency;

    @NotEmpty(message = "Purchase order must contain at least one item")
    @Valid
    private List<PurchaseOrderItemDTO> items;

    private BigDecimal shippingCost;

    private Instant expectedDeliveryDate;

    private String paymentTerms;

    private String shippingAddress;

    private String billingAddress;

    private String notes;
}
