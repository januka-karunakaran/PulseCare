package com.hospital.backend.model.supplychain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "sc_stock_counts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockCountSession {
    @Id
    private String id;
    @Builder.Default
    private String facilityId = "DEFAULT";
    private String countNumber;
    private String locationId;
    @Builder.Default
    private boolean blindCount = true;
    @Builder.Default
    private String status = "OPEN";
    @Builder.Default
    private List<CountLine> lines = new ArrayList<>();
    private String createdByUserId;
    private String approvedByUserId;
    private Instant createdAt;
    private Instant reconciledAt;
    @Version
    private Long version;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CountLine {
        private String itemId;
        private String sku;
        private BigDecimal expectedQuantity;
        private BigDecimal physicalCountQuantity;
        private BigDecimal varianceQuantity;
    }
}
