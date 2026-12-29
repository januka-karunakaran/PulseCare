package com.hospital.backend.model.supplychain;

import com.hospital.backend.enums.GoodsReceiptStatus;
import com.hospital.backend.enums.InspectionOutcome;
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

@Document(collection = "sc_goods_receipts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "sc_grn_num_uidx", def = "{'facilityId': 1, 'receiptNumber': 1}", unique = true),
        @CompoundIndex(name = "sc_grn_po_idx", def = "{'facilityId': 1, 'purchaseOrderId': 1}")
})
public class SupplyChainGoodsReceipt {
    @Id
    private String id;
    @Builder.Default
    private String facilityId = "DEFAULT";
    private String receiptNumber;
    private String purchaseOrderId;
    private String poNumber;
    private String supplierId;
    private String supplierDeliveryRef;
    private String receivingLocationId;
    private String receivedByUserId;
    private Instant receivedAt;
    @Builder.Default
    private GoodsReceiptStatus status = GoodsReceiptStatus.RECEIVED;
    @Builder.Default
    private List<GoodsReceiptLine> lines = new ArrayList<>();
    private String inspectionNotes;
    private String inspectedByUserId;
    private Instant inspectedAt;
    private String supplierInvoiceRef;
    private BigDecimal invoiceTotalLkr;
    private String invoiceDiscrepancyNotes;
    @Builder.Default
    private boolean postedToStock = false;
    private Instant postedAt;
    private String idempotencyKey;
    @Version
    private Long version;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class GoodsReceiptLine {
        private String itemId;
        private String sku;
        private BigDecimal orderedQuantity;
        private BigDecimal receivedQuantity;
        @Builder.Default
        private BigDecimal acceptedQuantity = BigDecimal.ZERO;
        @Builder.Default
        private BigDecimal rejectedQuantity = BigDecimal.ZERO;
        @Builder.Default
        private BigDecimal damagedQuantity = BigDecimal.ZERO;
        private String batchNumber;
        private LocalDate manufacturingDate;
        private LocalDate expiryDate;
        private BigDecimal unitCostLkr;
        private InspectionOutcome inspectionOutcome;
        private String discrepancyNotes;
    }
}
