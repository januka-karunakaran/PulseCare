package com.hospital.backend.model.lis;

import com.hospital.backend.enums.lis.LisDepartment;
import com.hospital.backend.enums.lis.LisProcessingStage;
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
import java.util.ArrayList;
import java.util.List;

@Document(collection = "lis_processing_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "lis_proc_order_spec_idx", def = "{'labOrderId': 1, 'specimenId': 1}"),
        @CompoundIndex(name = "lis_proc_stage_idx", def = "{'department': 1, 'currentStage': 1}")
})
public class LabProcessingRecord {

    @Id
    private String id;

    private String labOrderId;

    private String specimenId;

    private String patientId;

    private String testCode;

    private LisDepartment department;

    private LisProcessingStage currentStage;

    private String instrumentId;

    private String method;

    private String performedByUserId;

    private Instant startedAt;

    private Instant completedAt;

    @Builder.Default
    private List<StageTransitionEntry> stageHistory = new ArrayList<>();

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StageTransitionEntry {
        private LisProcessingStage fromStage;
        private LisProcessingStage toStage;
        private String actorUserId;
        private String notes;
        private Instant occurredAt;
    }
}
