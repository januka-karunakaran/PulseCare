package com.hospital.backend.model.supplychain;

import com.hospital.backend.enums.supplychain.ReservationStatus;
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

@Document(collection = "sc_reservations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "sc_res_idem_uidx", def = "{'facilityId': 1, 'idempotencyKey': 1}", unique = true, sparse = true),
        @CompoundIndex(name = "sc_res_status_exp_idx", def = "{'facilityId': 1, 'status': 1, 'expiresAt': 1}")
})
public class StockReservation {
    @Id
    private String id;
    @Builder.Default
    private String facilityId = "DEFAULT";
    private String itemId;
    private String sku;
    private String locationId;
    private String batchId;
    private BigDecimal quantity;
    private String referenceType;
    private String referenceId;
    private String idempotencyKey;
    @Builder.Default
    private ReservationStatus status = ReservationStatus.ACTIVE;
    private Instant expiresAt;
    private String createdByUserId;
    private Instant createdAt;
    private Instant releasedAt;
    @Version
    private Long version;
}
