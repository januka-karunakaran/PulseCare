package com.hospital.backend.model.supplychain;

import com.hospital.backend.enums.supplychain.StockTransferStatus;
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

@Document(collection = "sc_transfers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "sc_trf_num_uidx", def = "{'facilityId': 1, 'transferNumber': 1}", unique = true),
        @CompoundIndex(name = "sc_trf_status_idx", def = "{'facilityId': 1, 'status': 1}")
})
public class StockTransfer {
    @Id
    private String id;
    @Builder.Default
    private String facilityId = "DEFAULT";
    private String transferNumber;
    private String sourceLocationId;
    private String destinationLocationId;
    @Builder.Default
    private List<TransferLine> items = new ArrayList<>();
    @Builder.Default
    private StockTransferStatus status = StockTransferStatus.REQUESTED;
    private String requestedByUserId;
    private String approvedByUserId;
    private Instant dispatchedAt;
    private String receivedByUserId;
    private Instant receivedAt;
    private Instant createdAt;
    @Version
    private Long version;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TransferLine {
        private String itemId;
        private String sku;
        private String batchId;
        private BigDecimal requestedQuantity;
        private BigDecimal dispatchedQuantity;
        private BigDecimal receivedQuantity;
        private String discrepancyNotes;
    }
}
