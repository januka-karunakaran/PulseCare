package com.hospital.backend.model.supplychain;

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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "sc_purchase_orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "sc_po_num_uidx", def = "{'facilityId': 1, 'poNumber': 1}", unique = true),
        @CompoundIndex(name = "sc_po_sup_status_idx", def = "{'facilityId': 1, 'supplierId': 1, 'status': 1}")
})
public class SupplyChainPurchaseOrder {
    @Id
    private String id;
    @Builder.Default
    private String facilityId = "DEFAULT";
    private String poNumber;
    private String requisitionId;
    private String supplierId;
    private String supplierCode;
    private String supplierName;
    private String targetLocationId;
    @Builder.Default
    private String currency = "LKR";
    @Builder.Default
    private PurchaseOrderStatus status = PurchaseOrderStatus.DRAFT;
    @Builder.Default
    private List<PurchaseOrderLine> items = new ArrayList<>();
    @Builder.Default
    private BigDecimal subtotalLkr = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal taxTotalLkr = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal grandTotalLkr = BigDecimal.ZERO;
    private LocalDate expectedDeliveryDate;
    private String deliveryAddress;
    private String notes;
    @Builder.Default
    private String supplierDispatchStatus = "NOT_CONFIGURED";
    @Builder.Default
    private List<PoAuditEvent> history = new ArrayList<>();
    private String createdByUserId;
    private String approvedByUserId;
    private Instant approvedAt;
    private Instant issuedAt;
    private Instant createdAt;
    private Instant updatedAt;
    @Version
    private Long version;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PurchaseOrderLine {
        private String itemId;
        private String sku;
        private String itemName;
        private BigDecimal orderedQuantity;
        @Builder.Default
        private BigDecimal receivedQuantity = BigDecimal.ZERO;
        private String unitCode;
        private BigDecimal agreedUnitPriceLkr;
        @Builder.Default
        private BigDecimal taxRatePercent = BigDecimal.ZERO;
        private BigDecimal lineTotalLkr;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PoAuditEvent {
        private String action;
        private String actorUserId;
        private String notes;
        private Instant occurredAt;
    }
}
