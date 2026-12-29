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

@Document(collection = "sc_quarantine_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuarantineRecord {
    @Id
    private String id;
    @Builder.Default
    private String facilityId = "DEFAULT";
    private String batchId;
    private String batchNumber;
    private String itemId;
    private String sku;
    private String locationId;
    private BigDecimal quantity;
    private String reasonType;
    private String reasonNotes;
    @Builder.Default
    private String status = "QUARANTINED";
    private String quarantinedByUserId;
    private Instant quarantinedAt;
    private String resolvedByUserId;
    private Instant resolvedAt;
    @Version
    private Long version;
}
