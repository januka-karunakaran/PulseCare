package com.hospital.backend.model.supplychain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "sc_valuation_snapshots")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryValuationSnapshot {
    @Id
    private String id;
    @Builder.Default
    private String facilityId = "DEFAULT";
    private String locationId;
    @Builder.Default
    private String valuationMethod = "BATCH_ACQUISITION_COST";
    @Builder.Default
    private BigDecimal totalValuationLkr = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal totalUnits = BigDecimal.ZERO;
    @Builder.Default
    private List<ValuationLine> lines = new ArrayList<>();
    private String capturedByUserId;
    private Instant capturedAt;
    @Builder.Default
    private String disclaimer = "Operational inventory valuation only — not an audited statutory financial statement.";

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ValuationLine {
        private String itemId;
        private String sku;
        private String batchNumber;
        private BigDecimal quantity;
        private BigDecimal unitCostLkr;
        private BigDecimal lineValueLkr;
    }
}
