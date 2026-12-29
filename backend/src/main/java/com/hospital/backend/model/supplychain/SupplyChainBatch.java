package com.hospital.backend.model.supplychain;

import com.hospital.backend.enums.supplychain.SupplyChainBatchStatus;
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

@Document(collection = "sc_batches")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "sc_batch_item_loc_num_uidx", def = "{'facilityId': 1, 'itemId': 1, 'locationId': 1, 'batchNumber': 1}", unique = true),
        @CompoundIndex(name = "sc_batch_expiry_idx", def = "{'facilityId': 1, 'status': 1, 'expiryDate': 1}")
})
public class SupplyChainBatch {
    @Id
    private String id;
    @Builder.Default
    private String facilityId = "DEFAULT";
    private String itemId;
    private String sku;
    private String locationId;
    private String batchNumber;
    private String supplierId;
    private String supplierReference;
    private LocalDate manufacturingDate;
    private LocalDate expiryDate;
    private BigDecimal receivedQuantity;
    private BigDecimal remainingQuantity;
    private BigDecimal unitCostLkr;
    @Builder.Default
    private SupplyChainBatchStatus status = SupplyChainBatchStatus.ACTIVE;
    private Instant receivedAt;
    @Version
    private Long version;
}
