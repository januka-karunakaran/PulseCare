package com.hospital.backend.model;

import com.hospital.backend.enums.PurchaseOrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "pharmacy_purchase_orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "po_number_uidx", def = "{'poNumber': 1}", unique = true),
        @CompoundIndex(name = "po_supplier_status_idx", def = "{'supplierId': 1, 'status': 1}"),
        @CompoundIndex(name = "po_status_created_idx", def = "{'status': 1, 'createdAt': -1}"),
        @CompoundIndex(name = "po_requisition_idx", def = "{'requisitionId': 1}")
})
public class PurchaseOrder {

    @Id
    private String id;

    private String poNumber;

    private String requisitionId;

    private String supplierId;

    private String supplierCode;

    private String supplierName;

    @Builder.Default
    private String currency = "LKR";

    @Builder.Default
    private PurchaseOrderStatus status = PurchaseOrderStatus.DRAFT;

    @Builder.Default
    private List<PurchaseOrderItem> items = new ArrayList<>();

    @Builder.Default
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal taxTotal = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal discountTotal = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal shippingCost = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal grandTotal = BigDecimal.ZERO;

    private Instant expectedDeliveryDate;

    private String paymentTerms;

    private String shippingAddress;

    private String billingAddress;

    private String notes;

    @Builder.Default
    private Integer amendmentNumber = 0;

    private String createdByUserId;

    private String createdByUserName;

    private String approvedByUserId;

    private Instant approvedAt;

    private String cancelledByUserId;

    private Instant cancelledAt;

    private String cancellationReason;

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;
}
