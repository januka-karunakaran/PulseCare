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
import java.time.LocalDate;

@Document(collection = "sc_supplier_catalog_prices")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "sc_scp_sup_item_idx", def = "{'facilityId': 1, 'supplierId': 1, 'itemId': 1, 'effectiveFrom': -1}")
})
public class SupplierCatalogPrice {
    @Id
    private String id;
    @Builder.Default
    private String facilityId = "DEFAULT";
    private String supplierId;
    private String itemId;
    private String sku;
    private String supplierProductCode;
    private BigDecimal quotedUnitPriceLkr;
    @Builder.Default
    private String currency = "LKR";
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    @Builder.Default
    private Integer minimumOrderQuantity = 1;
    private Integer leadTimeDays;
    @Builder.Default
    private boolean active = true;
    private Instant createdAt;
    @Version
    private Long version;
}
