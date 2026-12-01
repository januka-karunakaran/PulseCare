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
public class AmendPurchaseOrderRequest {

    @NotBlank(message = "Amendment justification is required")
    private String amendmentReason;

    @NotEmpty(message = "Amended items are required")
    @Valid
    private List<PurchaseOrderItemDTO> items;

    private BigDecimal shippingCost;

    private Instant expectedDeliveryDate;

    private String notes;
}
