package com.hospital.backend.model;

import com.hospital.backend.enums.SupplierReturnStatus;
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

@Document(collection = "pharmacy_supplier_returns")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "sup_ret_number_uidx", def = "{'returnNumber': 1}", unique = true),
        @CompoundIndex(name = "sup_ret_supplier_idx", def = "{'supplierId': 1, 'status': 1}")
})
public class SupplierReturn {

    @Id
    private String id;

    private String returnNumber;

    private String supplierId;

    private String supplierName;

    private String purchaseOrderId;

    private String grnId;

    @Builder.Default
    private SupplierReturnStatus status = SupplierReturnStatus.DRAFT;

    @Builder.Default
    private List<SupplierReturnItem> items = new ArrayList<>();

    @Builder.Default
    private BigDecimal totalAmount = BigDecimal.ZERO;

    private String creditNoteReference;

    private String returnReason;

    private String returnedByUserId;

    private Instant returnedAt;

    private Instant dispatchedAt;

    private Instant completedAt;

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;
}
