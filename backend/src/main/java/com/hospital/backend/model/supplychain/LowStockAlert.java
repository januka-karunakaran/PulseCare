package com.hospital.backend.model.supplychain;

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

@Document(collection = "sc_low_stock_alerts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "sc_lsa_item_loc_status_idx", def = "{'facilityId': 1, 'itemId': 1, 'locationId': 1, 'alertStatus': 1}")
})
public class LowStockAlert {
    @Id
    private String id;
    @Builder.Default
    private String facilityId = "DEFAULT";
    private String itemId;
    private String sku;
    private String locationId;
    private BigDecimal availableQuantity;
    private BigDecimal reorderLevel;
    @Builder.Default
    private String alertStatus = "OPEN";
    private String acknowledgedByUserId;
    private Instant acknowledgedAt;
    private Instant createdAt;
    private Instant resolvedAt;
    @Version
    private Long version;
}
