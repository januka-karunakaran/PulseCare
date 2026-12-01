package com.hospital.backend.model;

import com.hospital.backend.enums.GoodsReceiptStatus;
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

@Document(collection = "pharmacy_goods_receipt_notes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "grn_number_uidx", def = "{'grnNumber': 1}", unique = true),
        @CompoundIndex(name = "grn_idempotency_uidx", def = "{'idempotencyKey': 1}", unique = true),
        @CompoundIndex(name = "grn_po_id_idx", def = "{'purchaseOrderId': 1}"),
        @CompoundIndex(name = "grn_received_at_idx", def = "{'receivedAt': -1}")
})
public class GoodsReceiptNote {

    @Id
    private String id;

    private String grnNumber;

    private String purchaseOrderId;

    private String poNumber;

    private String supplierId;

    private String supplierName;

    private String deliveryNoteNumber;

    private String invoiceReference;

    @Builder.Default
    private GoodsReceiptStatus status = GoodsReceiptStatus.RECEIVED;

    @Builder.Default
    private List<GoodsReceiptItem> items = new ArrayList<>();

    private Double totalReceivedQuantity;

    private Double totalAcceptedQuantity;

    private BigDecimal totalCost;

    private Instant receivedAt;

    private String receivedByUserId;

    private String receivedByUserName;

    private String idempotencyKey;

    private String notes;

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;
}
