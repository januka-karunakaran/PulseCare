package com.hospital.backend.model.lis;

import com.hospital.backend.enums.OrderPriority;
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

@Document(collection = "lis_worklist_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "lis_worklist_dept_stage_idx", def = "{'department': 1, 'stage': 1, 'createdAt': -1}"),
        @CompoundIndex(name = "lis_worklist_assignee_idx", def = "{'assignedToUserId': 1, 'stage': 1}")
})
public class LabWorklistItem {

    @Id
    private String id;

    private String labOrderId;

    private String specimenId;

    private String patientId;

    private String testCode;

    private LisDepartment department;

    private OrderPriority priority;

    private LisProcessingStage stage;

    private String assignedToUserId;

    private Instant assignedAt;

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;
}
