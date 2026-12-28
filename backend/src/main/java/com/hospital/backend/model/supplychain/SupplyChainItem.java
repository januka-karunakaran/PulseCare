package com.hospital.backend.model.supplychain;

import com.hospital.backend.enums.supplychain.InventoryClassification;
import com.hospital.backend.enums.supplychain.InventoryItemStatus;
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
import java.util.HashMap;
import java.util.Map;

@Document(collection = "sc_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "sc_item_tenant_sku_uidx", def = "{'facilityId': 1, 'sku': 1}", unique = true),
        @CompoundIndex(name = "sc_item_class_status_idx", def = "{'facilityId': 1, 'classification': 1, 'status': 1}")
})
public class SupplyChainItem {
    @Id
    private String id;
    @Builder.Default
    private String facilityId = "DEFAULT";
    private String sku;
    private String name;
    private String description;
    private String categoryId;
    private String subcategoryId;
    private String baseUnitCode;
    private InventoryClassification classification;
    @Builder.Default
    private InventoryItemStatus status = InventoryItemStatus.ACTIVE;
    @Builder.Default
    private boolean batchTracked = true;
    @Builder.Default
    private boolean expiryTracked = true;
    private Integer defaultReorderLevel;
    private BigDecimal standardUnitCostLkr;
    private String linkedPharmacyMedicineId;
    @Builder.Default
    private Map<String, String> attributes = new HashMap<>();
    private Instant createdAt;
    private Instant updatedAt;
    @Version
    private Long version;
}
