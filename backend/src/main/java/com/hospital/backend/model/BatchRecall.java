package com.hospital.backend.model;

import com.hospital.backend.enums.RecallLevel;
import com.hospital.backend.enums.RecallStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "pharmacy_batch_recalls")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "recall_num_uidx", def = "{'recallNumber': 1}", unique = true),
        @CompoundIndex(name = "recall_batch_med_idx", def = "{'medicineId': 1, 'batchNumber': 1}"),
        @CompoundIndex(name = "recall_status_idx", def = "{'status': 1}")
})
public class BatchRecall {

    @Id
    private String id;

    private String recallNumber;

    private String medicineId;

    private String medicineCode;

    private String medicineName;

    private String batchNumber;

    private String supplierId;

    private String reason;

    @Builder.Default
    private RecallLevel recallLevel = RecallLevel.HOSPITAL_LEVEL;

    @Builder.Default
    private RecallStatus status = RecallStatus.ACTIVE;

    private Double quarantinedQuantity;

    private String authorityReference;

    private String initiatedByUserId;

    private Instant initiatedAt;

    private Instant resolvedAt;

    private String resolutionNotes;

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;
}
