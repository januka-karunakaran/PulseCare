package com.hospital.backend.model.lis;

import com.hospital.backend.enums.lis.LisQcStatus;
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

@Document(collection = "lis_qc_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "lis_qc_test_inst_idx", def = "{'testCode': 1, 'instrumentId': 1, 'performedAt': -1}")
})
public class LabQualityControlRecord {

    @Id
    private String id;

    private String testCode;

    private String instrumentId;

    private String controlMaterialLot;

    private String controlLevel; // LOW, NORMAL, HIGH

    private Double measuredValue;

    private String unit;

    private Double acceptableMin;

    private Double acceptableMax;

    private LisQcStatus qcStatus;

    private String performedByUserId;

    private Instant performedAt;

    private String approvedByUserId;

    private Instant approvedAt;

    private Instant expiresAt;

    private String notes;

    @Version
    private Long version;
}
