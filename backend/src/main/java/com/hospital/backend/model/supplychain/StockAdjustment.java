package com.hospital.backend.model.supplychain;

import com.hospital.backend.enums.supplychain.AdjustmentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;

@Document(collection = "sc_stock_adjustments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockAdjustment {
    @Id
    private String id;
    @Builder.Default
    private String facilityId = "DEFAULT";
    private String adjustmentNumber;
    private String locationId;
    private String itemId;
    private String sku;
    private String batchId;
    private AdjustmentType adjustmentType;
    private BigDecimal quantity;
    private String reasonCode;
    private String supportingEvidenceRef;
    private boolean materialAdjustment;
    @Builder.Default
    private String status = "PENDING_APPROVAL";
    private String requestedByUserId;
    private String approvedByUserId;
    private Instant requestedAt;
    private Instant approvedAt;
    @Version
    private Long version;
}
