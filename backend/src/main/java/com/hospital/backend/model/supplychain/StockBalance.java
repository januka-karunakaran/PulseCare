package com.hospital.backend.model.supplychain;

import com.hospital.backend.enums.supplychain.StockStatus;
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

@Document(collection = "sc_stock_balances")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "sc_bal_item_loc_uidx", def = "{'facilityId': 1, 'itemId': 1, 'locationId': 1}", unique = true),
        @CompoundIndex(name = "sc_bal_loc_status_idx", def = "{'facilityId': 1, 'locationId': 1, 'stockStatus': 1}")
})
public class StockBalance {
    @Id
    private String id;
    @Builder.Default
    private String facilityId = "DEFAULT";
    private String itemId;
    private String sku;
    private String locationId;
    @Builder.Default
    private BigDecimal onHandQuantity = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal reservedQuantity = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal availableQuantity = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal quarantinedQuantity = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal reorderLevel = BigDecimal.ZERO;
    @Builder.Default
    private StockStatus stockStatus = StockStatus.OUT_OF_STOCK;
    @Builder.Default
    private boolean allowNegativeStock = false;
    private Instant lastMovementAt;
    private Instant updatedAt;
    @Version
    private Long version;

    public void recalculateDerivedFields() {
        BigDecimal onHand = onHandQuantity != null ? onHandQuantity : BigDecimal.ZERO;
        BigDecimal reserved = reservedQuantity != null ? reservedQuantity : BigDecimal.ZERO;
        BigDecimal quarantined = quarantinedQuantity != null ? quarantinedQuantity : BigDecimal.ZERO;
        BigDecimal reorder = reorderLevel != null ? reorderLevel : BigDecimal.ZERO;
        this.availableQuantity = onHand.subtract(reserved).subtract(quarantined);
        if (this.availableQuantity.compareTo(BigDecimal.ZERO) <= 0) {
            this.stockStatus = quarantined.compareTo(BigDecimal.ZERO) > 0 && onHand.compareTo(quarantined) == 0
                    ? StockStatus.QUARANTINED
                    : StockStatus.OUT_OF_STOCK;
        } else if (this.availableQuantity.compareTo(reorder) <= 0) {
            this.stockStatus = StockStatus.LOW_STOCK;
        } else {
            this.stockStatus = StockStatus.IN_STOCK;
        }
    }
}
