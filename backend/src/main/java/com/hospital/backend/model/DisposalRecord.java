package com.hospital.backend.model;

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

@Document(collection = "pharmacy_disposal_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "disp_num_uidx", def = "{'disposalNumber': 1}", unique = true),
        @CompoundIndex(name = "disp_batch_idx", def = "{'batchId': 1}")
})
public class DisposalRecord {

    @Id
    private String id;

    private String disposalNumber;

    private String medicineId;

    private String medicineCode;

    private String medicineName;

    private String batchId;

    private String batchNumber;

    private Double disposedQuantity;

    private BigDecimal unitCost;

    private BigDecimal totalDisposedCost;

    private String reason;

    private String disposalMethod;

    private String authorizedByUserId;

    private String witnessName;

    private String certificateReference;

    private Instant disposedAt;

    private Instant createdAt;
}
