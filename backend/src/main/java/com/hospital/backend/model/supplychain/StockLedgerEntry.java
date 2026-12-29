package com.hospital.backend.model.supplychain;

import com.hospital.backend.enums.supplychain.SupplyChainMovementType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;

@Document(collection = "sc_stock_ledger")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "sc_led_item_loc_date_idx", def = "{'facilityId': 1, 'itemId': 1, 'locationId': 1, 'occurredAt': -1}"),
        @CompoundIndex(name = "sc_led_ref_idx", def = "{'facilityId': 1, 'referenceType': 1, 'referenceId': 1}"),
        @CompoundIndex(name = "sc_led_idem_uidx", def = "{'facilityId': 1, 'idempotencyKey': 1}", unique = true, sparse = true)
})
public class StockLedgerEntry {
    @Id
    private String id;
    @Builder.Default
    private String facilityId = "DEFAULT";
    private String itemId;
    private String sku;
    private String locationId;
    private String batchId;
    private SupplyChainMovementType movementType;
    private BigDecimal quantity;
    private BigDecimal onHandAfter;
    private BigDecimal reservedAfter;
    private BigDecimal availableAfter;
    private BigDecimal unitCostLkr;
    private BigDecimal totalCostLkr;
    private String referenceType;
    private String referenceId;
    private String idempotencyKey;
    private String actorUserId;
    private String actorRole;
    private String reasonCode;
    private Instant occurredAt;
}
