package com.hospital.backend.dto.procurement;

import jakarta.validation.Valid;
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
public class UpdatePurchaseOrderRequest {

    private String supplierId;

    private String currency;

    @Valid
    private List<PurchaseOrderItemDTO> items;

    private BigDecimal shippingCost;

    private Instant expectedDeliveryDate;

    private String paymentTerms;

    private String shippingAddress;

    private String billingAddress;

    private String notes;
}
