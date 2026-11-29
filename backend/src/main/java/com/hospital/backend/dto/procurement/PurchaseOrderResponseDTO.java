package com.hospital.backend.dto.procurement;

import com.hospital.backend.enums.PurchaseOrderStatus;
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
public class PurchaseOrderResponseDTO {

    private String id;
    private String poNumber;
    private String requisitionId;
    private String supplierId;
    private String supplierCode;
    private String supplierName;
    private String currency;
    private PurchaseOrderStatus status;
    private List<PurchaseOrderItemDTO> items;
    private BigDecimal subtotal;
    private BigDecimal taxTotal;
    private BigDecimal discountTotal;
    private BigDecimal shippingCost;
    private BigDecimal grandTotal;
    private Instant expectedDeliveryDate;
    private String paymentTerms;
    private String shippingAddress;
    private String billingAddress;
    private String notes;
    private Integer amendmentNumber;
    private String createdByUserId;
    private String createdByUserName;
    private String approvedByUserId;
    private Instant approvedAt;
    private String cancelledByUserId;
    private Instant cancelledAt;
    private String cancellationReason;
    private Instant createdAt;
    private Instant updatedAt;
    private Long version;
}
